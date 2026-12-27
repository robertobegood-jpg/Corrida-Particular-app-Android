package com.corridaparticular.app

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.platform.app.InstrumentationRegistry
import com.corridaparticular.app.data.*
import com.corridaparticular.app.share.*
import com.corridaparticular.app.util.Pix
import com.google.zxing.*
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import org.junit.Assert.*
import org.junit.Test

class DocumentoTest {
    @Test fun documentosA4() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val anterior = Repo.config.value
        val cfg = Config(nome = "Marina Silva", cidadePix = "São Paulo", pix = "exemplo@example.com",
            telefone = "(11) 90000-0000", veiculo = "Sedan prata", placa = "ABC1D23")
        val agendada = Corrida(clienteNome = "Ana Costa", origem = Endereco(texto = "Rua das Flores, 180 · Vila Mariana"),
            destino = Endereco(texto = "Aeroporto de Congonhas · São Paulo"), minutos = 32.0, distanciaKm = 12.4,
            valor = 59.90, obs = "Entrada pelo portão principal.")
        val pendente = agendada.concluir().copy(gorjeta = 5.0)
        try {
            Repo.config.value = cfg
            for (tipo in TipoDoc.entries) {
                val c = when (tipo) {
                    TipoDoc.FATURA -> pendente
                    TipoDoc.RECIBO -> pendente.receber(FormaPagamento.PIX, 5.0)
                    else -> agendada
                }
                val pdf = Compartilhar.gerarPdf(ctx, c, tipo)
                PdfRenderer(ParcelFileDescriptor.open(pdf, ParcelFileDescriptor.MODE_READ_ONLY)).use { doc ->
                    assertEquals(1, doc.pageCount)
                    doc.openPage(0).use { pagina ->
                        assertEquals(595, pagina.width)
                        assertEquals(842, pagina.height)
                        if (tipo == TipoDoc.FATURA) {
                            val w = 1190
                            val h = 1684
                            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                            bitmap.eraseColor(Color.WHITE)
                            pagina.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                            val pixels = IntArray(w * h)
                            bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
                            val imagem = BinaryBitmap(HybridBinarizer(RGBLuminanceSource(w, h, pixels)))
                            assertEquals(Pix.cobranca(cfg, 64.90), QRCodeReader().decode(imagem).text)
                        }
                    }
                }
            }
            val longa = pendente.copy(paradas = List(20) { agendada.origem }, obs = "Entrega na portaria. ".repeat(160))
            val pdf = Compartilhar.gerarPdf(ctx, longa, TipoDoc.FATURA)
            PdfRenderer(ParcelFileDescriptor.open(pdf, ParcelFileDescriptor.MODE_READ_ONLY)).use {
                assertTrue(it.pageCount > 1)
            }
        } finally {
            Repo.config.value = anterior
        }
    }
}
