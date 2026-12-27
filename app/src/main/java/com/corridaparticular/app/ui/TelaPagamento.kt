package com.corridaparticular.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.TripOrigin
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.corridaparticular.app.data.*
import com.corridaparticular.app.share.Compartilhar
import com.corridaparticular.app.share.TipoDoc
import com.corridaparticular.app.ui.theme.Oficina
import com.corridaparticular.app.util.*

@Composable
internal fun TipoServico(frete: Frete?, alterar: (Frete?) -> Unit) {
    Secao("Serviço") {
        Segmentado(listOf(false, true), frete != null, { if (it) "Frete" else "Passageiro" },
            { alterar(if (it) frete ?: Frete() else null) })
        if (frete != null) {
            CampoTexto("Encomenda", frete.descricao, { alterar(frete.copy(descricao = it)) })
            CampoTexto("Quem recebe · nome e contato", frete.destinatario, { alterar(frete.copy(destinatario = it)) })
        }
    }
}

internal fun lerGorjeta(texto: String): Double? = when {
    texto.isEmpty() -> 0.0
    texto.matches(Regex("[0-9]{1,7}([,.][0-9]{0,2})?")) -> texto.replace(',', '.').toDoubleOrNull()
    else -> null
}

@Composable
internal fun TelaPagamento(c: Corrida, sair: String, abrirFatura: Boolean = false, fechar: () -> Unit) {
    var fatura by rememberSaveable(c.id) { mutableStateOf(abrirFatura) }
    if (fatura && c.pendente) {
        TelaFatura(c, sair, fechar)
        return
    }
    val ctx = LocalContext.current
    val cores = Oficina.cores
    val cfg by Repo.config.collectAsState()
    var forma by rememberSaveable(c.id) { mutableStateOf(FormaPagamento.PIX) }
    var extra by rememberSaveable(c.id) {
        mutableStateOf(if (c.gorjeta > 0) c.gorjeta.decimal(2) else "")
    }
    var confirmar by remember { mutableStateOf(false) }
    var origem by remember(c.id) { mutableStateOf(c.origem) }
    var destino by remember(c.id) { mutableStateOf(c.destino) }
    var obs by rememberSaveable(c.id) { mutableStateOf(c.obs) }
    val gorjeta = lerGorjeta(extra)
    val previa = if (c.pendente) c.copy(gorjeta = gorjeta ?: 0.0) else c
    fun salvar(dados: Corrida) {
        Repo.salvarCorrida(dados.copy(origem = origem, destino = destino, obs = obs))
    }
    BackHandler { salvar(previa); fechar() }
    key(c.id, c.pendente) {
        Tela(
            titulo = if (c.pendente) "Receber *pagamento*." else "Pagamento *recebido*.",
            eyebrow = "${c.servico} · ${c.clienteNome}",
        ) {
            Moldura {
                Hud(if (previa.gorjeta > 0) "${c.servico} · ${c.valor.reais()}" else if (c.pendente) "Total a receber" else "Total recebido")
                if (previa.gorjeta > 0) Hud("Gorjeta + ${previa.gorjeta.reais()}")
                Text(previa.total.reais(), style = Oficina.tipos.heading, color = cores.inkStrong)
                if (!c.pendente) Hud(c.pagamento?.titulo.orEmpty(), cor = cores.verdeInk)
                if (c.distanciaKm > 0 || c.minutos > 0) {
                    Text("${c.distanciaKm.kmTexto()} · ${minutosTexto(c.minutos)} · Parado ${minutosTexto(c.minutosParado)}",
                        style = Oficina.tipos.bodySm, color = cores.muted)
                }
                if (c.minutosEspera > 0) Text("Espera de ${minutosTexto(c.minutosEspera)} · ${c.valorEspera.reais()} já incluídos",
                    style = Oficina.tipos.bodySm, color = cores.muted)
                c.frete?.let {
                    Text(listOf(it.descricao, it.destinatario).filter(String::isNotBlank).joinToString(" · ").ifBlank { "Encomenda" },
                        style = Oficina.tipos.body, color = cores.ink)
                }
            }
            if (c.pendente) {
                Secao("Forma de pagamento") {
                    FormaPagamento.entries.chunked(2).forEach { par ->
                        Segmentado(par, forma, { it.titulo }, { forma = it })
                    }
                    CampoTexto("Gorjeta opcional", extra, { extra = it }, teclado = KeyboardType.Decimal, prefixo = "R$")
                    if (gorjeta == null) Text("Use um valor como 5,50.", color = cores.danger)
                }
                if (forma == FormaPagamento.PIX && gorjeta != null) {
                    val codigo = remember(cfg, previa.total) { Pix.cobranca(cfg, previa.total) }
                    if (codigo != null) {
                        val qr = remember(codigo) { Pix.qrCode(codigo).asImageBitmap() }
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(qr, "Pix de ${previa.total.reais()}", Modifier.size(248.dp))
                            Text("${cfg.nome} · ${previa.total.reais()}", style = Oficina.tipos.heading, color = cores.ink)
                        }
                        BotaoSecundario("Copiar código Pix", {
                            copiar(ctx, "Pix", codigo)
                            ctx.toast("Código Pix copiado")
                        }, Modifier.fillMaxWidth())
                    } else {
                        Text("QR indisponível. Confira o valor, seu nome, cidade e chave Pix em Mais › Configurações. Para celular, use +55 e DDD.",
                            style = Oficina.tipos.body, color = cores.ambarInk)
                    }
                    Text("Confira o depósito no banco antes de confirmar.", style = Oficina.tipos.body, color = cores.ink)
                }
                BotaoPrimario("Recebi ${previa.total.reais()}", { confirmar = true }, Modifier.fillMaxWidth(), habilitado = gorjeta != null)
                BotaoSecundario("Receber depois", {
                    if (gorjeta == null) {
                        ctx.toast("Corrija o valor da gorjeta antes de continuar.")
                    } else {
                        salvar(previa)
                        fatura = true
                    }
                }, Modifier.fillMaxWidth())
                if (confirmar) Confirmar("Confirmar recebimento?", "${forma.titulo} · ${previa.total.reais()}",
                    onConfirmar = { confirmar = false; salvar(c.receber(forma, previa.gorjeta)) }, onCancelar = { confirmar = false })
            } else {
                val recibo = c.copy(origem = origem, destino = destino, obs = obs)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BotaoSecundario("Recibo texto", {
                        salvar(c)
                        Compartilhar.whatsappTexto(ctx, c.telefone, Compartilhar.texto(recibo, TipoDoc.RECIBO))
                    }, Modifier.weight(1f))
                    BotaoSecundario("Recibo PDF", {
                        salvar(c)
                        Compartilhar.whatsappPdf(ctx, recibo, TipoDoc.RECIBO)
                    }, Modifier.weight(1f))
                }
                BotaoPrimario(sair, { salvar(c); fechar() }, Modifier.fillMaxWidth())
            }
            Secao(if (c.pendente) "Detalhes da fatura" else "Detalhes do recibo") {
                CampoEndereco("Origem", origem, { origem = it }, icone = Icons.Filled.TripOrigin)
                CampoEndereco("Destino", destino, { destino = it }, localAtual = true, icone = Icons.Filled.Flag)
                CampoTexto("Observação (opcional)", obs, { obs = it })
            }
        }
    }
}

@Composable
internal fun TelaFatura(c: Corrida, sair: String, fechar: () -> Unit) {
    val ctx = LocalContext.current
    val cfg by Repo.config.collectAsState()
    val cores = Oficina.cores
    val codigo = remember(cfg, c.total) { Pix.cobranca(cfg, c.total) }
    BackHandler { fechar() }
    Tela(titulo = "Enviar *fatura*.", eyebrow = "${c.servico} · ${c.clienteNome}") {
        Moldura {
            Hud("Pagamento pendente", cor = cores.ambarInk)
            Text(c.total.reais(), style = Oficina.tipos.heading, color = cores.inkStrong)
            if (c.gorjeta > 0) {
                Text("${c.servico} ${c.valor.reais()} + gorjeta ${c.gorjeta.reais()}", style = Oficina.tipos.bodySm, color = cores.muted)
            }
            Text(c.dataHora.dataHoraTexto(), style = Oficina.tipos.bodySm, color = cores.muted)
        }
        Secao("Cobrança pelo WhatsApp") {
            if (cfg.pix.isBlank()) {
                Text("A fatura sairá sem Pix. Para incluir a chave, cadastre-a em Mais › Configurações e reabra a fatura pelo histórico.",
                    style = Oficina.tipos.body, color = cores.ambarInk)
            } else {
                Text("Chave Pix: ${cfg.pix}", style = Oficina.tipos.body, color = cores.ink)
                Text(if (codigo != null) "O texto inclui o Pix Copia e Cola. O PDF inclui o QR Code."
                    else "A fatura inclui a chave. Para gerar o QR Code, confira o valor, o nome, a cidade e a chave em Mais › Configurações.",
                    style = Oficina.tipos.bodySm, color = cores.muted)
            }
            BotaoPrimario("Fatura por texto", {
                Compartilhar.whatsappTexto(ctx, c.telefone, Compartilhar.texto(c, TipoDoc.FATURA))
            }, Modifier.fillMaxWidth())
            BotaoSecundario("Fatura em PDF", {
                Compartilhar.whatsappPdf(ctx, c, TipoDoc.FATURA)
            }, Modifier.fillMaxWidth())
        }
        Text("Salvo em Agenda › Histórico. Quando receber, toque em ⋯ › Receber pagamento para confirmar e emitir o recibo.",
            style = Oficina.tipos.bodySm, color = cores.muted)
        BotaoTexto(sair, fechar, Modifier.fillMaxWidth())
    }
}
