package com.corridaparticular.app.share

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.corridaparticular.app.data.Config
import com.corridaparticular.app.data.Corrida
import com.corridaparticular.app.data.Repo
import com.corridaparticular.app.util.Pix
import com.corridaparticular.app.util.dataHoraTexto
import com.corridaparticular.app.util.kmTexto
import com.corridaparticular.app.util.minutosTexto
import com.corridaparticular.app.util.reais
import com.corridaparticular.app.util.toast
import java.io.File

enum class TipoDoc(val titulo: String) {
    ORCAMENTO("Orçamento de corrida"),
    CONFIRMACAO("Confirmação de corrida agendada"),
    FATURA("Fatura de corrida"),
    RECIBO("Recibo de corrida");

    val finalizado get() = this == FATURA || this == RECIBO

    fun rotuloTotal(c: Corrida) = when (this) {
        FATURA -> "Total a pagar"
        RECIBO -> if (c.pagamento != null) "Total recebido" else "Valor total"
        else -> "Valor estimado"
    }

    fun validar(c: Corrida) {
        if (finalizado) {
            require(c.status == Corrida.STATUS_CONCLUIDA)
            require(c.pendente == (this == FATURA))
        }
    }
}

object Compartilhar {

    /** Deixa só os números e coloca o 55 do Brasil quando faltar. */
    fun normalizarFone(f: String): String {
        var d = f.filter { it.isDigit() }.trimStart('0')
        if (d.length in 10..11) d = "55$d"
        return d
    }

    // ---------------- Texto ----------------

    private fun titulo(c: Corrida, tipo: TipoDoc) = if (c.frete == null) tipo.titulo else
        tipo.titulo.replace("corrida agendada", "frete agendado").replace("corrida", "frete")

    fun texto(c: Corrida, tipo: TipoDoc, cfg: Config = Repo.config.value): String = buildString {
        tipo.validar(c)
        appendLine("*${titulo(c, tipo)}* " + if (c.frete == null) "🚗" else "📦")
        appendLine("*${tipo.rotuloTotal(c)}: ${c.total.reais()}*")
        if (tipo == TipoDoc.FATURA) {
            appendLine("Pagamento pendente")
            if (cfg.pix.isNotBlank()) appendLine("Chave Pix: ${cfg.pix.trim()}")
        }
        if (tipo == TipoDoc.RECIBO) c.pagamento?.let { appendLine("Pagamento: ${it.titulo}") }
        if (tipo.finalizado && c.gorjeta > 0) {
            appendLine("${c.servico}: ${c.valor.reais()} · Gorjeta: ${c.gorjeta.reais()}")
        }
        appendLine()
        if (c.clienteNome.isNotBlank()) appendLine("Cliente: ${c.clienteNome}")
        appendLine("Data: ${c.dataHora.dataHoraTexto()}")
        c.frete?.let {
            if (it.descricao.isNotBlank()) appendLine("Encomenda: ${it.descricao}")
            if (it.destinatario.isNotBlank()) appendLine("Recebedor: ${it.destinatario}")
        }
        appendLine()
        if (c.origem.texto.isNotBlank()) appendLine("📍 Origem: ${c.origem.texto}")
        c.paradas.forEachIndexed { i, p -> appendLine("➕ Parada ${i + 1}: ${p.texto}") }
        if (c.destino.texto.isNotBlank()) appendLine("🏁 Destino: ${c.destino.texto}")
        appendLine()
        if (c.distanciaKm > 0) appendLine("Distância: ${c.distanciaKm.kmTexto()}")
        if (c.minutos > 0) {
            val extra = if (!tipo.finalizado && c.minutosAtraso >= 1) " (inclui ${minutosTexto(c.minutosAtraso)} de trânsito)" else ""
            appendLine((if (tipo.finalizado) "Duração: " else "Tempo previsto: ") + minutosTexto(c.minutos) + extra)
        }
        if (c.bandeira2) appendLine("Tarifa: bandeira 2")
        appendLine()
        if (tipo.finalizado && c.valorEspera > 0) {
            appendLine("Inclui espera de ${minutosTexto(c.minutosEspera)}: ${c.valorEspera.reais()}")
        }
        if (!tipo.finalizado) {
            val t = Repo.tarifas.value
            appendLine("⏳ Espera: ${t.esperaGratisMin} min grátis no embarque e em cada parada; depois ${t.esperaPorMinuto.reais()}/min.")
            appendLine("_Previsão com base no trânsito do horário. O valor final pode variar conforme o percurso real._")
        }
        if (!tipo.finalizado && cfg.pix.isNotBlank()) appendLine("Chave Pix: ${cfg.pix}")
        if (c.obs.isNotBlank()) { appendLine(); appendLine("Obs.: ${c.obs}") }
        val assinatura = listOf(cfg.nome, cfg.telefone).filter { it.isNotBlank() }.joinToString(" • ")
        if (assinatura.isNotBlank()) { appendLine(); append(assinatura) }
        val carro = listOf(cfg.veiculo, cfg.placa).filter { it.isNotBlank() }.joinToString(" - ")
        if (carro.isNotBlank()) { appendLine(); append("Veículo: $carro") }
        if (tipo == TipoDoc.FATURA) {
            Pix.cobranca(cfg, c.total)?.let { append("\n\nPix Copia e Cola\n$it") }
        }
    }.trim()

    fun whatsappTexto(ctx: Context, telefone: String, mensagem: String) {
        val fone = normalizarFone(telefone)
        val url = "https://wa.me/$fone?text=${Uri.encode(mensagem)}"
        try {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            val envio = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, mensagem)
            ctx.startActivity(Intent.createChooser(envio, "Enviar mensagem"))
        }
    }

    // ---------------- PDF ----------------

    fun whatsappPdf(ctx: Context, c: Corrida, tipo: TipoDoc) {
        val arquivo = try { gerarPdf(ctx, c, tipo) } catch (e: Exception) {
            ctx.toast("Não foi possível gerar o PDF: ${e.message}")
            return
        }
        compartilharArquivo(ctx, arquivo, "application/pdf", c.telefone, titulo(c, tipo))
    }

    fun compartilharArquivo(ctx: Context, arquivo: File, mime: String, telefone: String = "", titulo: String = "Enviar") {
        val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".fileprovider", arquivo)
        val base = Intent(Intent.ACTION_SEND)
            .setType(mime)
            .putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val fone = normalizarFone(telefone)
        if (mime == "application/pdf") {
            if (fone.isNotEmpty()) base.putExtra("jid", "$fone@s.whatsapp.net")
            for (pacote in listOf("com.whatsapp", "com.whatsapp.w4b")) {
                try {
                    ctx.startActivity(Intent(base).setPackage(pacote))
                    return
                } catch (e: ActivityNotFoundException) { /* tenta o próximo */ }
            }
        }
        ctx.startActivity(Intent.createChooser(base, titulo))
    }

    fun pastaCompartilhar(ctx: Context): File = File(ctx.cacheDir, "compartilhar").apply { mkdirs() }

    fun gerarPdf(ctx: Context, c: Corrida, tipo: TipoDoc): File {
        tipo.validar(c)
        val cfg = Repo.config.value
        val prefixo = when (tipo) {
            TipoDoc.FATURA -> "fatura"
            TipoDoc.RECIBO -> "recibo"
            TipoDoc.CONFIRMACAO -> "confirmacao"
            TipoDoc.ORCAMENTO -> "orcamento"
        }
        val nomeCliente = c.clienteNome.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').take(20)
        val arquivo = File(pastaCompartilhar(ctx), "${prefixo}_${nomeCliente.ifBlank { "corrida" }}_${System.currentTimeMillis()}.pdf")
        arquivo.outputStream().use { saida ->
            DocumentoPdf(c, tipo, cfg, titulo(c, tipo)).gravar(saida)
        }
        return arquivo
    }
}
