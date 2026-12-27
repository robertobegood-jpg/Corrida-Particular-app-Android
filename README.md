<p align="center">
  <img src="docs/icone.png" width="112" alt="Ícone do app Corrida Particular">
</p>

<h1 align="center">Corrida Particular</h1>

<p align="center">
  App Android gratuito e de código aberto para <b>motoristas particulares</b>:<br>
  taxímetro por GPS, orçamento com previsão de trânsito, agenda de corridas, clientes e recibos pelo WhatsApp.
</p>

<p align="center">
  <a href="https://github.com/robertobegood-jpg/Corrida-Particular-app-Android/releases/latest"><b>⬇️ Baixar o APK</b></a> ·
  <a href="#-cafezinho-para-o-dev"><b>☕ Apoiar o projeto</b></a> ·
  <a href="https://github.com/robertobegood-jpg/Corrida-Particular-app-Android/issues"><b>💬 Sugestões e problemas</b></a>
</p>

<p align="center">
  <img src="docs/prints/taximetro.png" width="200" alt="Taxímetro em corrida">
  <img src="docs/prints/orcamento.png" width="200" alt="Orçamento com valor estimado">
  <img src="docs/prints/agenda.png" width="200" alt="Agenda de corridas">
  <img src="docs/prints/taximetro_claro.png" width="200" alt="Tema claro">
</p>

---

## Funções

**Menu inferior:** Taxímetro • Orçamento • Agenda • Clientes • Mais

### 🚕 Taxímetro
- Conta pelo GPS: bandeirada + km rodado + hora parada (abaixo de 10 km/h).
- Bandeira 1 e 2 (horário noturno e domingo configuráveis), pausar e retomar.
- **Aguardando passageiro:** tempo grátis no embarque ou numa parada e, depois, cobrança por minuto somada automaticamente.
- Continua rodando ao trocar de aba, com a tela bloqueada ou em outro app. O valor fica visível na notificação.
- Ao finalizar, abre a tela de pagamento e salva o serviço no histórico.

### Pagamento e recibo
- Em **Mais → Configurações**, informe nome, cidade e chave Pix do motorista. Para celular, inclua +55 e DDD.
- Escolha Pix, dinheiro, débito ou crédito. A gorjeta opcional entra no total do QR Code e do Pix Copia e Cola.
- Confira o recebimento no banco ou na maquininha antes de confirmar. O app registra o pagamento manualmente.
- Em corridas comuns, agendadas e fretes, **Receber depois** abre a fatura sem dar baixa no pagamento. Envie por WhatsApp em texto ou PDF. A chave Pix cadastrada vai nos dois formatos. Com nome, cidade, chave válida e valor positivo, o texto inclui Pix Copia e Cola e o PDF inclui QR Code.
- Para reenviar, abra **Agenda → Histórico → ⋯ → Enviar fatura**. Ao receber, escolha **Receber pagamento** e confirme. As pendências ficam fora dos ganhos.
- Orçamento, confirmação, fatura e recibo usam mensagens curtas no celular e PDFs em A4 com valor em destaque, margens e páginas numeradas.
- Compartilhe o recibo em texto ou PDF pelo WhatsApp após confirmar ou pelo histórico.

### Encomendas
- Escolha **Frete** no taxímetro ou orçamento. Informe a encomenda e quem recebe. O frete usa as mesmas tarifas da corrida e pode ser agendado.

### 🧮 Orçamento
- Cliente cadastrado (origem já preenchida) ou corrida avulsa.
- Paradas, destino e horário ("agora" ou data e hora futura).
- Tempo de viagem com **previsão de trânsito** da TomTom para o horário escolhido.
- Envio por WhatsApp em texto ou PDF, agendamento ou início direto do taxímetro.
- Modo manual (km e minutos) para quando não houver internet.

### 🗓️ Agenda
- Corridas agendadas por dia, com lembrete antes do horário.
- Iniciar o taxímetro, concluir, editar, enviar confirmação ou cancelar.
- Histórico com ganhos do dia e do mês, recibos e "repetir corrida".

### 👥 Clientes
- Nome, WhatsApp, observações, endereços de embarque (Casa, Trabalho…) e destinos frequentes.
- **Importação dos contatos do celular** (nome, telefone e endereços).

### 🧭 Navegação
- Abre a rota no **Google Maps** com todas as paradas, ou leva até cada ponto pelo **Waze**, Maps ou outro app de GPS.

### ⚙️ Mais
- Tarifas, dados do motorista (saem no orçamento e no recibo), chave TomTom, backup e restauração.
- Tema escuro, claro ou o do sistema.

### 🎨 Visual
Segue o sistema visual **Oficina**, o mesmo do app [Em Dia](https://github.com/robertobegood-jpg/Manutencao-Veiculos-app-Android): cantos retos, linhas finas e tipografia Archivo, Inter, Geist Mono e Instrument Serif. A única cor própria é o **amarelo táxi**, no valor do taxímetro e no ícone.

---

## Instalação

1. Baixe o arquivo `.apk` da [última versão](https://github.com/robertobegood-jpg/Corrida-Particular-app-Android/releases/latest) pelo celular.
2. Abra o arquivo e permita **"instalar apps desconhecidos"** quando o Android pedir.
3. **Atualizações:** a partir da versão 1.4, o próprio app avisa quando sai uma versão nova (ou em *Mais › Verificar atualizações*) e instala por cima com um toque. Os dados continuam salvos.

> 💡 Prefere atualizar tudo num lugar só? Use o [Obtainium](https://github.com/ImranR98/Obtainium) (gratuito e de código aberto): adicione o link deste repositório e ele avisa e instala as novas versões.

> Requer Android 8.0 ou superior.

### Primeiros passos
1. **Mais › Tarifas:** ajuste os valores (os de fábrica são só exemplos).
2. **Mais › Configurações:** preencha seus dados e toque em **Adicionar chave** e cole sua chave gratuita da [TomTom](https://developer.tomtom.com/) (usada para buscar endereços e calcular rotas com trânsito).
3. Na primeira corrida, permita **Localização** e **Notificações**.
4. Para o taxímetro não parar em segundo plano: *Configurações do Android › Apps › Corrida Particular › Bateria → Sem restrições*. Nos Xiaomi, ative também a *Inicialização automática*.

---

## Privacidade

- **Não há servidor nem cadastro.** Clientes, corridas e configurações ficam só no seu celular.
- A localização é usada apenas pelo taxímetro, durante a corrida.
- Desde a versão 1.6.1, a chave TomTom fica separada no aparelho. A restauração mantém a chave local. Em outro celular, cadastre a chave novamente.
- Backups anteriores podem incluir a chave. Evite compartilhá-los. Os novos ainda contêm dados de clientes e configurações do Pix.
- Para contribuir, ative a verificação antes de cada commit com `git config --local core.hooksPath .githooks`. Ela bloqueia arquivos locais e formatos comuns de chave TomTom no Git.
- Os endereços digitados são enviados à TomTom, com a **sua** chave, só para busca e cálculo de rota.
- Para checar atualizações, o app consulta a página de Releases deste repositório no GitHub (nenhum dado seu é enviado).
- O backup é um arquivo `.json` que você salva ou envia para onde quiser.

### Permissões
| Permissão | Para quê |
|---|---|
| Localização | Medir a distância no taxímetro e usar "minha localização" nos endereços |
| Notificações | Mostrar o taxímetro em andamento e os lembretes da agenda |
| Contatos | Importar clientes (opcional) |
| Internet | Busca de endereços e rotas na TomTom |
| Instalar apps | Instalar as atualizações do próprio app (só quando você toca em "Atualizar") |

---

## ☕ Cafezinho para o Dev

O app é gratuito. Se ele ajuda no seu trabalho, você pode apoiar o desenvolvimento com um Pix de qualquer valor. Também dá para fazer isso direto no app, em **Mais › Pagar um cafezinho ao Dev**, com QR Code.

- **Chave Pix (e-mail):** `robertobegood+itau@gmail.com`
- **Nome:** Roberto Santos da Silva

**Pix copia e cola** (valor livre):
```
00020126500014br.gov.bcb.pix0128robertobegood+itau@gmail.com5204000053039865802BR5923ROBERTO SANTOS DA SILVA6009SAO PAULO62070503***63040CE3
```

Obrigado! 💛

---

## Para desenvolvedores

Kotlin + Jetpack Compose, usando só as bibliotecas do Android e o [ZXing](https://github.com/zxing/zxing) (QR Code). Fontes sob a SIL Open Font License (veja `app/src/main/assets/fonts/licencas`).

```
app/src/main/java/com/corridaparticular/app/
  MainActivity.kt          menu inferior e navegação
  data/                    modelos, armazenamento local (Repo) e cálculo das tarifas
  net/                     TomTom (busca e rotas com trânsito) e localização
  taximetro/               serviço do taxímetro em segundo plano (GPS)
  share/                   mensagens de WhatsApp e geração de PDF
  agenda/                  lembretes das corridas agendadas
  util/                    Pix, contatos, navegação, atualizações e formatação
  ui/theme/                tema Oficina (cores, fontes) e o visor amarelo do taxímetro
  ui/                      componentes Oficina e telas
```

**Revisão visual:** um push no branch `revisao` roda os testes de tela ([Paparazzi](https://github.com/cashapp/paparazzi)) e publica os prints de todas as telas, nos temas claro e escuro, no branch `revisao-telas`.

**Compilar:** abra a pasta no Android Studio e use *Build › Build APK(s)*, ou rode `./gradlew assembleDebug`. Sem a chave oficial, o APK sai assinado com a chave de debug padrão — funciona normalmente, mas não atualiza por cima da versão oficial.

**Publicar uma versão** (mantenedor): suba `versionCode` e `versionName` em `app/build.gradle.kts`, faça o commit e crie uma tag `vX.Y`. O GitHub Actions compila, assina e publica a Release com o APK.

Sugestões e correções são bem-vindas por [issues](https://github.com/robertobegood-jpg/Corrida-Particular-app-Android/issues) e pull requests.

## Licença

[GPL-3.0](LICENSE) — você pode usar, estudar, modificar e redistribuir, desde que as versões derivadas também sejam abertas sob a mesma licença.

Desenvolvido por Roberto Santos da Silva.
