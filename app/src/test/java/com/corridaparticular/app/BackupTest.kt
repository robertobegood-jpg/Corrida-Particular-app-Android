package com.corridaparticular.app

import com.corridaparticular.app.data.Config
import com.corridaparticular.app.data.Repo
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class BackupTest {
    @Test fun backupSemChaveMesmoAoRestaurarArquivoAntigo() {
        val original = Repo.exportarJson()
        val cfg = Repo.config.value
        try {
            val exemplo = "teste"
            Repo.config.value = Config(nome = "Motorista", chaveTomTom = exemplo)
            val backup = JSONObject(Repo.exportarJson())
            val config = backup.getJSONObject("config")
            assertFalse(config.has("chaveTomTom"))
            config.put("chaveTomTom", "antiga")
            Repo.importarJson(backup.toString()).getOrThrow()
            assertEquals(exemplo, Repo.config.value.chaveTomTom)
            assertEquals("Motorista", Repo.config.value.nome)
            assertFalse(Repo.exportarJson().contains("chaveTomTom"))
            Repo.config.value = Config()
            Repo.importarJson(backup.toString()).getOrThrow()
            assertEquals("", Repo.config.value.chaveTomTom)
        } finally {
            Repo.config.value = cfg
            Repo.importarJson(original).getOrThrow()
        }
    }
}
