@file:OptIn(ExperimentalMaterial3Api::class)

package com.corridaparticular.app.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.corridaparticular.app.agenda.Lembrete
import com.corridaparticular.app.data.Calculo
import com.corridaparticular.app.data.Repo
import com.corridaparticular.app.data.Tarifas
import com.corridaparticular.app.data.Tema
import com.corridaparticular.app.data.TemaStore
import com.corridaparticular.app.ui.theme.Oficina
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.corridaparticular.app.net.TomTom
import com.corridaparticular.app.util.Atualizacao
import com.corridaparticular.app.share.Compartilhar
import com.corridaparticular.app.util.decimal
import com.corridaparticular.app.util.paraDouble
import com.corridaparticular.app.util.reais
import com.corridaparticular.app.util.toast
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val URL_GITHUB = "https://github.com/robertobegood-jpg/Corrida-Particular-app-Android"

@Composable
fun TelaMais(state: AppState) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var sub by rememberSaveable { mutableStateOf("") }
    if (sub.isNotEmpty()) BackHandler { sub = "" }
    when (sub) {
        "config" -> TelaConfig { sub = "" }
        "tarifas" -> TelaTarifas { sub = "" }
        "backup" -> TelaBackup { sub = "" }
        "cafe" -> TelaCafezinho { sub = "" }
        else -> Tela(titulo = "Ajustes e *dados*.", eyebrow = "05/Mais", rolavel = false) {
            val c = Oficina.cores
            val tema by TemaStore.tema.collectAsState()
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                ItemMenu("Tarifas", "Bandeirada, km, minuto, hora parada, espera e bandeira 2.", { sub = "tarifas" })
                Linha()
                ItemMenu("Configurações", "Seus dados, chave TomTom e lembretes.", { sub = "config" })
                Linha()
                ItemMenu("Backup e restauração", "Clientes, corridas e ajustes num arquivo.", { sub = "backup" })
                Linha()
                ItemMenu("Histórico de corridas", "Ganhos do dia e do mês.", { state.aba = Aba.AGENDA })
                Linha()
                ItemMenu("Pague um cafezinho", "Apoie quem fez este app, via Pix.", { sub = "cafe" })
                Linha()
                ItemMenu("Verificar atualizações", "Versão instalada: ${Atualizacao.versaoInstalada(ctx)}.", {
                    scope.launch {
                        ctx.toast("Verificando…")
                        Atualizacao.verificar(ctx, manual = true)
                            .onSuccess { v -> if (v != null) EstadoAtualizacao.disponivel = v else ctx.toast("Você já está na versão mais recente") }
                            .onFailure { ctx.toast("Sem conexão com o GitHub. Tente mais tarde.") }
                    }
                })
                Linha()
                ItemMenu("Código aberto", "Ver o projeto no GitHub, sugerir melhorias ou relatar problemas.", {
                    ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(URL_GITHUB)))
                })
                Linha()
                Column(Modifier.padding(16.dp)) {
                    Hud("Tema")
                    Spacer(Modifier.height(8.dp))
                    Segmentado(
                        opcoes = Tema.entries.toList(),
                        selecionada = tema,
                        rotulo = { it.rotulo },
                        onSelecionar = { TemaStore.definir(it) },
                    )
                }
                Linha()
                Hud(
                    "Corrida Particular · versão ${Atualizacao.versaoInstalada(ctx)}",
                    Modifier.padding(16.dp),
                    cor = c.faint,
                )
            }
        }
    }
}

// ------------------------------------------------------------------ Configurações

@Composable
internal fun TelaConfig(onVoltar: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val cfg = remember { Repo.config.value }
    var nome by remember { mutableStateOf(cfg.nome) }
    var fone by remember { mutableStateOf(cfg.telefone) }
    var veiculo by remember { mutableStateOf(cfg.veiculo) }
    var placa by remember { mutableStateOf(cfg.placa) }
    var cidadePix by remember { mutableStateOf(cfg.cidadePix) }
    var pix by remember { mutableStateOf(cfg.pix) }
    var chave by remember { mutableStateOf(cfg.chaveTomTom) }
    var editarChave by remember { mutableStateOf(false) }
    var lembrete by remember { mutableStateOf(cfg.lembreteMin.toString()) }
    var testando by remember { mutableStateOf(false) }

    fun salvar() {
        val ajustes = cfg.copy(
                nome = nome.trim(), telefone = fone.trim(), veiculo = veiculo.trim(), placa = placa.trim(),
                pix = pix.trim(), cidadePix = cidadePix.trim(), chaveTomTom = chave.trim(),
                lembreteMin = lembrete.trim().toIntOrNull()?.coerceIn(0, 24 * 60) ?: 30,
        )
        try {
            Repo.salvarConfig(ajustes)
        } catch (_: java.io.IOException) {
            ctx.toast("Não foi possível salvar. Verifique o espaço disponível.")
            return
        }
        Lembrete.reagendarTodas(ctx)
        ctx.toast("Configurações salvas")
        onVoltar()
    }

    Tela(
        titulo = "Seus *dados*.",
        eyebrow = "Mais · configurações",
        onVoltar = onVoltar,
        acoes = { BotaoTexto("Salvar", { salvar() }) },
    ) {
        Secao("Motorista · sai no orçamento e no recibo") {
            CampoTexto("Seu nome ou nome da empresa", nome, { nome = it })
            CampoTexto("Seu WhatsApp", fone, { fone = it }, teclado = KeyboardType.Phone)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoTexto("Veículo", veiculo, { veiculo = it }, Modifier.weight(1.4f))
                CampoTexto("Placa", placa, { placa = it.uppercase() }, Modifier.weight(1f))
            }
            CampoTexto("Sua chave Pix", pix, { pix = it }, ajuda = "Celular com +55 e DDD, CPF, CNPJ, e-mail ou chave aleatória.")
            CampoTexto("Cidade do recebedor Pix", cidadePix, { cidadePix = it }, ajuda = "Para gerar o QR Code, informe nome, chave e cidade.")
        }

        Secao("Rotas e trânsito · TomTom") {
            Text(
                "Para buscar endereços e calcular a rota com previsão de trânsito, crie uma chave gratuita no site da TomTom " +
                    "(menu “API Keys” depois do cadastro) e toque em Adicionar chave.",
                style = Oficina.tipos.bodySm, color = Oficina.cores.muted,
            )
            if (editarChave) {
                CampoTexto("Chave da API TomTom", chave, { chave = it.trim() }, teclado = KeyboardType.Password,
                    ajuda = "Salva só neste aparelho. A chave fica fora dos backups.")
                BotaoTexto("Cancelar edição", { chave = cfg.chaveTomTom; editarChave = false })
            } else {
                BotaoSecundario(if (chave.isBlank()) "Adicionar chave" else "Alterar chave", {
                    editarChave = true
                }, Modifier.fillMaxWidth())
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BotaoAcao("Criar chave", Icons.Filled.OpenInBrowser, {
                    ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://developer.tomtom.com/")))
                }, Modifier.weight(1f))
                BotaoAcao(if (testando) "Testando…" else "Testar chave", Icons.Filled.NetworkCheck, {
                    testando = true
                    scope.launch {
                        try {
                            val r = TomTom.buscar(chave.trim(), "Avenida Paulista, São Paulo")
                            ctx.toast(if (r.isNotEmpty()) "Chave funcionando ✓" else "A chave respondeu, mas sem resultados")
                        } catch (e: Exception) {
                            ctx.toast(e.message ?: "Falhou")
                        } finally {
                            testando = false
                        }
                    }
                }, Modifier.weight(1f), habilitado = chave.isNotBlank() && !testando)
            }
        }

        Secao("Agenda") {
            CampoTexto("Avisar antes da corrida", lembrete, { lembrete = it.filter { c -> c.isDigit() } }, teclado = KeyboardType.Number, sufixo = "minutos")
        }

        BotaoPrimario("Salvar", { salvar() }, Modifier.fillMaxWidth().height(56.dp))
    }
}

// ------------------------------------------------------------------ Tarifas

@Composable
internal fun TelaTarifas(onVoltar: () -> Unit) {
    val ctx = LocalContext.current
    val t = remember { Repo.tarifas.value }
    var bandeirada by remember { mutableStateOf(t.bandeirada.decimal()) }
    var porKm by remember { mutableStateOf(t.porKm.decimal()) }
    var porMin by remember { mutableStateOf(t.porMinuto.decimal()) }
    var porHora by remember { mutableStateOf(t.porHoraParada.decimal()) }
    var esperaGratis by remember { mutableStateOf(t.esperaGratisMin.toString()) }
    var esperaMin by remember { mutableStateOf(t.esperaPorMinuto.decimal()) }
    var minimo by remember { mutableStateOf(t.valorMinimo.decimal()) }
    var b2Pct by remember { mutableStateOf(t.bandeira2Pct.decimal(0)) }
    var b2Ini by remember { mutableStateOf(t.b2HoraInicio.toString()) }
    var b2Fim by remember { mutableStateOf(t.b2HoraFim.toString()) }
    var b2Dom by remember { mutableStateOf(t.b2Domingo) }

    fun montar(): Tarifas = Tarifas(
        bandeirada = bandeirada.paraDouble() ?: t.bandeirada,
        porKm = porKm.paraDouble() ?: t.porKm,
        porMinuto = porMin.paraDouble() ?: t.porMinuto,
        porHoraParada = porHora.paraDouble() ?: t.porHoraParada,
        esperaGratisMin = esperaGratis.toIntOrNull()?.coerceIn(0, 120) ?: t.esperaGratisMin,
        esperaPorMinuto = esperaMin.paraDouble() ?: t.esperaPorMinuto,
        valorMinimo = minimo.paraDouble() ?: t.valorMinimo,
        bandeira2Pct = b2Pct.paraDouble() ?: t.bandeira2Pct,
        b2HoraInicio = b2Ini.toIntOrNull()?.coerceIn(0, 23) ?: t.b2HoraInicio,
        b2HoraFim = b2Fim.toIntOrNull()?.coerceIn(0, 23) ?: t.b2HoraFim,
        b2Domingo = b2Dom,
    )

    fun salvar() {
        Repo.salvarTarifas(montar())
        ctx.toast("Tarifas salvas")
        onVoltar()
    }

    val c = Oficina.cores
    Tela(
        titulo = "Quanto *cobrar*.",
        eyebrow = "Mais · tarifas",
        onVoltar = onVoltar,
        acoes = { BotaoTexto("Salvar", { salvar() }) },
    ) {
        Secao("Valores") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoTexto("Bandeirada", bandeirada, { bandeirada = it }, Modifier.weight(1f), KeyboardType.Decimal, prefixo = "R$ ")
                CampoTexto("Por km", porKm, { porKm = it }, Modifier.weight(1f), KeyboardType.Decimal, prefixo = "R$ ")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoTexto("Por minuto", porMin, { porMin = it }, Modifier.weight(1f), KeyboardType.Decimal, prefixo = "R$ ")
                CampoTexto("Hora parada", porHora, { porHora = it }, Modifier.weight(1f), KeyboardType.Decimal, prefixo = "R$ ")
            }
            CampoTexto("Valor mínimo", minimo, { minimo = it }, teclado = KeyboardType.Decimal, prefixo = "R$ ")
            Text(
                "• Orçamento: bandeirada + km + minutos de viagem (com trânsito).\n" +
                    "• Taxímetro: bandeirada + km rodado + tempo parado (abaixo de 10 km/h), cobrado pela hora parada.",
                style = Oficina.tipos.bodySm, color = c.muted,
            )
        }

        Secao("Espera do passageiro") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoTexto("Tempo grátis", esperaGratis, { esperaGratis = it.filter { c -> c.isDigit() }.take(3) }, Modifier.weight(1f), KeyboardType.Number, sufixo = "min")
                CampoTexto("Depois, por minuto", esperaMin, { esperaMin = it }, Modifier.weight(1f), KeyboardType.Decimal, prefixo = "R$ ")
            }
            Text(
                "No taxímetro, toque em “Aguardando passageiro” ao chegar no embarque ou numa parada. " +
                    "O tempo grátis vale para cada espera; passou dele, cada minuto é somado ao valor da corrida.",
                style = Oficina.tipos.bodySm, color = c.muted,
            )
        }

        Secao("Bandeira 2") {
            CampoTexto("Acréscimo", b2Pct, { b2Pct = it }, teclado = KeyboardType.Decimal, sufixo = "%")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoTexto("Das (hora)", b2Ini, { b2Ini = it.filter { c -> c.isDigit() }.take(2) }, Modifier.weight(1f), KeyboardType.Number, sufixo = "h")
                CampoTexto("Até (hora)", b2Fim, { b2Fim = it.filter { c -> c.isDigit() }.take(2) }, Modifier.weight(1f), KeyboardType.Number, sufixo = "h")
            }
            LinhaMarcavel("Domingo o dia todo", b2Dom, { b2Dom = it })
            Text("Use o mesmo horário nos dois campos para desativar o horário noturno.", style = Oficina.tipos.bodySm, color = c.muted)
        }

        val ex = Calculo.estimativa(montar(), 10.0, 25.0, false)
        Moldura {
            Hud("Exemplo · 10 km e 25 min")
            Spacer(Modifier.height(6.dp))
            Text(ex.total.reais(), style = Oficina.tipos.displayMd, color = c.inkStrong)
            Text("Com bandeira 2: ${Calculo.estimativa(montar(), 10.0, 25.0, true).total.reais()}", style = Oficina.tipos.bodySm, color = c.muted)
        }

        BotaoPrimario("Salvar tarifas", { salvar() }, Modifier.fillMaxWidth().height(56.dp))
    }
}

// ------------------------------------------------------------------ Backup

@Composable
internal fun TelaBackup(onVoltar: () -> Unit) {
    val ctx = LocalContext.current
    val clientes by Repo.clientes.collectAsState()
    val corridas by Repo.corridas.collectAsState()
    var pendente by remember { mutableStateOf<String?>(null) }

    fun nomeArquivo() = "backup_corridas_" + SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.US).format(Date()) + ".json"

    val salvarArquivo = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            runCatching {
                ctx.contentResolver.openOutputStream(uri)?.use { it.write(Repo.exportarJson().toByteArray()) }
            }.onSuccess { ctx.toast("Backup salvo") }.onFailure { ctx.toast("Erro ao salvar: ${it.message}") }
        }
    }
    val abrirArquivo = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { ctx.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) } }
                .onSuccess { pendente = it }
                .onFailure { ctx.toast("Não foi possível ler o arquivo") }
        }
    }

    val c = Oficina.cores
    Tela(titulo = "Seus dados *seguros*.", eyebrow = "Mais · backup", onVoltar = onVoltar) {
        Secao("Seus dados") {
            LinhaInfo("Clientes", clientes.size.toString())
            LinhaInfo("Corridas (agenda + histórico)", corridas.size.toString())
        }
        Secao("Fazer backup") {
            Text("Gera um arquivo com clientes, endereços, corridas, tarifas e configurações. A chave TomTom fica no aparelho e não é substituída ao restaurar.", style = Oficina.tipos.bodySm, color = c.muted)
            BotaoAcao("Salvar arquivo no celular", Icons.Filled.SaveAlt, { salvarArquivo.launch(nomeArquivo()) }, Modifier.fillMaxWidth(), principal = true)
            BotaoAcao("Enviar por Drive ou WhatsApp", Icons.Filled.Share, {
                val f = File(Compartilhar.pastaCompartilhar(ctx), nomeArquivo())
                f.writeText(Repo.exportarJson())
                Compartilhar.compartilharArquivo(ctx, f, "application/json", titulo = "Enviar backup")
            }, Modifier.fillMaxWidth())
        }
        Secao("Restaurar") {
            Text(
                "Atenção: restaurar substitui todos os dados atuais pelos do arquivo.",
                style = Oficina.tipos.bodySm, color = c.danger,
            )
            BotaoAcao("Importar arquivo de backup", Icons.Filled.Restore, {
                abrirArquivo.launch(arrayOf("application/json", "application/octet-stream", "text/plain", "*/*"))
            }, Modifier.fillMaxWidth())
        }
    }

    pendente?.let { texto ->
        Confirmar(
            "Restaurar backup?",
            "Os dados atuais serão substituídos.",
            "Restaurar",
            perigo = true,
            onConfirmar = {
                pendente = null
                Repo.importarJson(texto)
                    .onSuccess { n -> Lembrete.reagendarTodas(ctx); ctx.toast("Backup restaurado: $n cliente(s)") }
                    .onFailure { ctx.toast(it.message ?: "Arquivo inválido") }
            },
            onCancelar = { pendente = null },
        )
    }
}
