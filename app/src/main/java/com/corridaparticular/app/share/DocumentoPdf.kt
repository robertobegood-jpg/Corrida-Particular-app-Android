package com.corridaparticular.app.share

import android.graphics.*
import android.graphics.pdf.PdfDocument
import com.corridaparticular.app.data.*
import com.corridaparticular.app.util.*
import java.io.OutputStream

/** A4, em pontos. Cabeçalho e rodapé se repetem nas páginas de continuação. */
internal class DocumentoPdf(
    private val c: Corrida,
    private val tipo: TipoDoc,
    private val cfg: Config,
    private val titulo: String,
) {
    private val tinta = Color.rgb(22, 35, 49)
    private val cinza = Color.rgb(72, 87, 101)
    private val amarelo = Color.rgb(255, 193, 32)
    private val linha = Color.rgb(199, 208, 216)
    private val doc = PdfDocument()
    private lateinit var pagina: PdfDocument.Page
    private val cv get() = pagina.canvas
    private var numero = 0
    private var y = 0f
    private val emissao = System.currentTimeMillis().dataHoraTexto()
    private val margem = 36f
    private val direita = 559f
    private val largura = direita - margem

    private fun estilo(tam: Float, cor: Int = tinta, forte: Boolean = false) =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cor
            textSize = tam
            typeface = if (forte) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }

    private val corpo = estilo(16f)
    private val detalhe = estilo(13f, cinza)
    private val etiqueta = estilo(12f, cinza, true)
    private val destaque = estilo(16f, tinta, true)

    private fun fimDireita(valor: String, base: Float, p: Paint) {
        cv.drawText(valor, direita - p.measureText(valor), base, p)
    }

    private fun abrirPagina() {
        if (numero > 0) doc.finishPage(pagina)
        pagina = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, ++numero).create())
        cv.drawRect(margem, 31f, margem + 7f, 51f, estilo(1f, amarelo))
        cv.drawText("Corrida Particular", margem + 15f, 47f, destaque)
        fimDireita("Emitido em $emissao", 46f, detalhe)
        cv.drawLine(margem, 60f, direita, 60f, estilo(1f, linha))
        cv.drawText(titulo, margem, 96f, estilo(25f, tinta, true))
        cv.drawLine(margem, 787f, direita, 787f, estilo(1f, linha))
        cv.drawText(titulo, margem, 808f, detalhe)
        fimDireita("Página $numero", 808f, detalhe)
        y = 113f
    }

    private fun reservar(altura: Float) {
        if (y + altura > 773f) abrirPagina()
    }

    private fun linhas(texto: String, p: Paint, max: Float = largura): List<String> = buildList {
        for (paragrafo in texto.lines()) {
            var resto = paragrafo.trim()
            while (resto.isNotEmpty()) {
                var n = p.breakText(resto, true, max, null).coerceAtLeast(1)
                if (n < resto.length && resto[n] != ' ') {
                    val espaco = resto.lastIndexOf(' ', n)
                    if (espaco > 0) n = espaco
                }
                add(resto.take(n).trimEnd())
                resto = resto.drop(n).trimStart()
            }
        }
    }

    private fun paragrafo(texto: String, p: Paint = corpo, passo: Float = 21f) {
        for (trecho in linhas(texto, p)) {
            reservar(passo)
            cv.drawText(trecho, margem, y + passo - 5f, p)
            y += passo
        }
    }

    private fun bloco(rotulo: String, texto: String) {
        if (texto.isBlank()) return
        reservar(48f)
        cv.drawText(rotulo.uppercase(PT_BR), margem, y + 13f, etiqueta)
        y += 18f
        paragrafo(texto)
        y += 9f
    }

    private fun secao(titulo: String) {
        reservar(79f)
        cv.drawLine(margem, y + 4f, direita, y + 4f, estilo(1f, linha))
        cv.drawText(titulo, margem, y + 27f, destaque)
        y += 36f
    }

    private fun ponto(rotulo: String, endereco: String, destino: Boolean = false) {
        if (endereco.isBlank()) return
        val trechos = linhas(endereco, corpo, largura - 23f)
        reservar(48f)
        val x = margem + 6f
        val marcador = estilo(1f, tinta)
        if (destino) {
            cv.drawRect(x - 5f, y + 4f, x + 5f, y + 14f, marcador)
        } else {
            cv.drawCircle(x, y + 9f, 5.5f, marcador)
            cv.drawCircle(x, y + 9f, 3f, estilo(1f, amarelo))
        }
        cv.drawText(rotulo.uppercase(PT_BR), margem + 23f, y + 13f, etiqueta)
        y += 18f
        for (trecho in trechos) {
            reservar(21f)
            cv.drawText(trecho, margem + 23f, y + 16f, corpo)
            y += 21f
        }
        y += 9f
    }

    private fun item(nome: String, valor: String) {
        if (corpo.measureText(nome) + destaque.measureText(valor) > largura - 12f) {
            bloco(nome, valor)
            return
        }
        reservar(23f)
        cv.drawText(nome, margem, y + 17f, corpo)
        fimDireita(valor, y + 17f, destaque)
        y += 23f
    }

    private fun total() {
        val fatura = tipo == TipoDoc.FATURA
        val qr = if (fatura) Pix.cobranca(cfg, c.total) else null
        val chave = if (fatura) cfg.pix.trim().takeIf { it.length <= 100 && it.none(Char::isISOControl) }.orEmpty() else ""
        val max = if (qr == null) largura - 40f else largura - 192f
        val info = when (tipo) {
            TipoDoc.FATURA -> "Pagamento pendente"
            TipoDoc.RECIBO -> c.pagamento?.let { "Pagamento · ${it.titulo}" } ?: "Serviço concluído"
            TipoDoc.CONFIRMACAO -> "Agendamento confirmado"
            TipoDoc.ORCAMENTO -> "Previsão para o trajeto"
        }
        val chaves = linhas(chave, corpo, max)
        val altura = maxOf(if (qr == null) 104f else 166f, if (chave.isBlank()) 0f else 128f + 21f * chaves.size)
        val caixa = RectF(margem, y, direita, y + altura)
        cv.drawRoundRect(caixa, 10f, 10f, estilo(1f, Color.rgb(255, 249, 228)))
        cv.drawRoundRect(caixa, 10f, 10f, estilo(1f, amarelo).apply { style = Paint.Style.STROKE })
        val x = margem + 18f
        cv.drawText(tipo.rotuloTotal(c).uppercase(PT_BR), x, y + 25f, etiqueta)
        val preco = c.total.reais()
        val fonte = estilo(34f, tinta, true)
        if (fonte.measureText(preco) > max) fonte.textSize *= max / fonte.measureText(preco)
        cv.drawText(preco, x, y + 62f, fonte)
        cv.drawText(info, x, y + 86f, corpo)
        if (chave.isNotBlank()) {
            cv.drawText("CHAVE PIX", x, y + 111f, etiqueta)
            chaves.forEachIndexed { i, trecho -> cv.drawText(trecho, x, y + 132f + i * 21f, corpo) }
        }
        if (qr != null) {
            val topo = y + (altura - 140f) / 2
            cv.drawBitmap(Pix.qrCode(qr), null, RectF(direita - 154f, topo, direita - 14f, topo + 140f), null)
        }
        y += altura + 12f
        if (tipo.finalizado && c.gorjeta > 0) {
            item(c.servico, c.valor.reais())
            item("Gorjeta", c.gorjeta.reais())
        }
        if (!tipo.finalizado || (fatura && chave.isEmpty())) bloco("Chave Pix", cfg.pix)
    }

    private fun percurso() {
        y += 4f
        item(if (tipo.finalizado) "Data do serviço" else "Data prevista", c.dataHora.dataHoraTexto())
        y += 8f
        bloco("Cliente", c.clienteNome)
        c.frete?.let {
            bloco("Encomenda", it.descricao)
            bloco("Recebedor", it.destinatario)
        }
        ponto("Origem", c.origem.texto)
        c.paradas.forEachIndexed { i, parada -> ponto("Parada ${i + 1}", parada.texto) }
        ponto("Destino", c.destino.texto, destino = true)
        bloco("Observações", c.obs)
        if (c.distanciaKm > 0) item("Distância", c.distanciaKm.kmTexto())
        if (c.minutos > 0) item(if (tipo.finalizado) "Duração" else "Tempo previsto", minutosTexto(c.minutos))
        if (!tipo.finalizado && c.minutosAtraso >= 1) item("Trânsito incluído", minutosTexto(c.minutosAtraso))
        if (c.minutosParado >= 1) item("Tempo parado", minutosTexto(c.minutosParado))
        if (tipo.finalizado && c.minutosEspera >= 1) item("Espera", minutosTexto(c.minutosEspera))
        if (tipo.finalizado && c.valorEspera > 0) item("Espera já incluída", c.valorEspera.reais())
        if (c.bandeira2) item("Tarifa", "Bandeira 2")
    }

    private fun estimativa() {
        val t = Repo.tarifas.value
        val d = Calculo.estimativa(t, c.distanciaKm, c.minutos, c.bandeira2)
        if (c.distanciaKm > 0 && d.total == Calculo.arred(c.valor)) {
            secao("Cálculo da estimativa")
            item("Bandeirada", d.bandeirada.reais())
            item("Quilometragem (${t.porKm.reais()}/km)", d.km.reais())
            item("Tempo (${t.porMinuto.reais()}/min)", d.tempo.reais())
            if (d.adicionalB2 > 0) item("Adicional da bandeira 2", d.adicionalB2.reais())
            if (d.aplicouMinimo) item("Valor mínimo aplicado", t.valorMinimo.reais())
        }
        y += 8f
        reservar(54f)
        paragrafo("A estimativa pode variar conforme o trajeto e o trânsito. No embarque e em cada parada, " +
            "a espera tem ${t.esperaGratisMin} min grátis. Depois, custa ${t.esperaPorMinuto.reais()} por minuto.", detalhe, 18f)
    }

    fun gravar(saida: OutputStream) {
        try {
            abrirPagina()
            total()
            percurso()
            if (!tipo.finalizado) estimativa()
            val motorista = listOf(cfg.nome, cfg.telefone).filter { it.isNotBlank() }.joinToString("  ·  ")
            val veiculo = listOf(cfg.veiculo, cfg.placa).filter { it.isNotBlank() }.joinToString("  ·  ")
            if (motorista.isNotEmpty() || veiculo.isNotEmpty()) {
                y += 8f
                secao("Motorista")
                paragrafo(motorista)
                paragrafo(veiculo, detalhe, 18f)
            }
            doc.finishPage(pagina)
            doc.writeTo(saida)
        } finally {
            doc.close()
        }
    }
}
