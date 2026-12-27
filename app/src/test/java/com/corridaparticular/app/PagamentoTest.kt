package com.corridaparticular.app

import com.corridaparticular.app.data.*
import com.corridaparticular.app.share.Compartilhar
import com.corridaparticular.app.share.TipoDoc
import com.corridaparticular.app.taximetro.TaxiDados
import com.corridaparticular.app.ui.lerGorjeta
import com.corridaparticular.app.util.Pix
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class PagamentoTest {
    private val cfg = Config(nome = "José", cidadePix = "São Paulo", pix = "motorista@example.com")

    @Test fun valorPix() {
        val pagamento = Corrida(valor = 18.90).concluir().receber(FormaPagamento.PIX, 2.15)
        val codigo = Pix.cobranca(cfg, pagamento.total)!!
        assertTrue(codigo.contains("540521.05"))
        assertTrue(codigo.contains("5904JOSE6009SAO PAULO"))
        assertTrue(codigo.contains(cfg.pix))
        assertFalse(codigo.contains(Pix.Dev.CHAVE))
        assertEquals("29B1", Pix.crc16("123456789"))
        assertEquals(Pix.crc16(codigo.dropLast(4)), codigo.takeLast(4))
        assertTrue(Pix.cobranca(cfg.copy(pix = "+55 (11) 90000-0000"), 1.0)!!.contains("+5511900000000"))
    }

    @Test fun semPixInvalido() {
        listOf("", "123", "abc", "x@x", "+551").forEach { assertNull(Pix.cobranca(cfg.copy(pix = it), 15.0)) }
        assertNull(Pix.cobranca(cfg.copy(nome = ""), 15.0))
        assertNull(Pix.cobranca(cfg.copy(cidadePix = ""), 15.0))
        assertNull(Pix.cobranca(cfg, 0.0))
    }

    @Test fun gorjeta() {
        assertEquals(0.0, lerGorjeta(""))
        assertEquals(2.55, lerGorjeta("2,55"))
        assertEquals(2.55, lerGorjeta("2.55"))
        listOf("2,555", "-2", "NaN", "2..5", "1e5").forEach { assertNull(lerGorjeta(it)) }
    }

    @Test fun freteAgendado() {
        val frete = Frete("Flores", "Ana")
        val agendada = Corrida(frete = frete, obs = "Portaria", valor = 20.0)
        val dados = TaxiDados(agendadaId = agendada.id, frete = frete, valor = 25.0)
        val c = Corrida.fromJson(dados.paraCobranca(Tarifas(), agendada).toJson())
        assertTrue(c.pendente)
        assertEquals(agendada.id, c.id)
        assertEquals("Portaria", c.obs)
        assertEquals(Corrida.STATUS_CONCLUIDA, c.status)
        for (forma in FormaPagamento.entries) {
            val pago = Corrida.fromJson(c.receber(forma, 3.50).toJson())
            assertEquals(28.5, pago.total, 0.001)
            assertFalse(pago.pendente)
            assertEquals(frete, pago.frete)
            assertEquals(forma, pago.pagamento)
            val texto = Compartilhar.texto(pago, TipoDoc.RECIBO, cfg)
            listOf("Flores", "Ana", "28,50", "3,50", forma.titulo).forEach { assertTrue(texto.contains(it)) }
            assertFalse(texto.contains(cfg.pix))
        }
    }

    @Test fun faturaPendentePorOrigem() {
        val agendada = Corrida(valor = 25.0)
        val avulsa = TaxiDados(valor = 25.0)
        val casos = listOf(agendada.concluir(), avulsa.paraCobranca(Tarifas(), null),
            avulsa.copy(agendadaId = agendada.id).paraCobranca(Tarifas(), agendada))
        for (caso in casos) {
            val pendente = Corrida.fromJson(caso.copy(gorjeta = 3.50).toJson())
            val texto = Compartilhar.texto(pendente, TipoDoc.FATURA, cfg)
            listOf("Fatura", "Pagamento pendente", "Total a pagar", "28,50", "3,50", cfg.pix,
                Pix.cobranca(cfg, 28.50)!!).forEach { assertTrue(it, texto.contains(it)) }
            listOf("Recibo", "Total recebido", "estimado", Pix.Dev.CHAVE).forEach { assertFalse(texto.contains(it)) }
            assertTrue(pendente.pendente)
            assertNull(pendente.pagamento)
            assertThrows(IllegalArgumentException::class.java) { TipoDoc.RECIBO.validar(pendente) }
            val paga = pendente.receber(FormaPagamento.PIX, pendente.gorjeta)
            assertThrows(IllegalArgumentException::class.java) { TipoDoc.FATURA.validar(paga) }
            val recibo = Compartilhar.texto(paga, TipoDoc.RECIBO, cfg)
            assertTrue(recibo.contains("Total recebido"))
            assertFalse(recibo.contains(cfg.pix))
        }
    }

    @Test fun faturaSemQr() {
        val frete = Corrida(frete = Frete("Livros", "Ana"), valor = 50.0).concluir()
        val texto = Compartilhar.texto(frete, TipoDoc.FATURA, cfg.copy(cidadePix = ""))
        assertTrue(texto.contains("Fatura de frete"))
        assertTrue(texto.contains(cfg.pix))
        assertFalse(texto.contains("Copia e Cola"))
        assertFalse(Compartilhar.texto(frete, TipoDoc.FATURA, Config()).contains("Pix"))
    }

    @Test fun historicoAntigo() {
        val anterior = Corrida.fromJson(JSONObject().put("valor", 15.0).put("status", "CONCLUIDA"))
        assertEquals(15.0, anterior.total, 0.0)
        assertNull(anterior.frete)
        assertFalse(anterior.pendente)
    }
}
