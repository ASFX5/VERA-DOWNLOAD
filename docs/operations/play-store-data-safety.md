# Preenchimento do Data Safety, Play Console e Cloudflare Pages (`v1.0.1`)

Guia pronto para copiar e preencher na **Google Play Console** e publicar as páginas estáticas gratuitas no **Cloudflare Pages** com o domínio `soluxmart.com`.

- **Desenvolvedor / Entidade:** `Joao Salazar (SoluxMart)`
- **E-mail público (Play Console, Política e Feedback do app):** `support@soluxmart.com`
- **URL do site do app:** `https://vera-downloader.soluxmart.com`
- **URL da Política de Privacidade:** `https://vera-downloader.soluxmart.com/privacy-policy`
- **URL de Suporte / Exclusão de Dados:** `https://vera-downloader.soluxmart.com/support`

*(Seu e-mail pessoal não é exibido em nenhuma página pública nem no código-fonte.)*

---

## 1. Publicar as páginas gratuitas no Cloudflare Pages (`vera-downloader.soluxmart.com`)

A pasta estática `site/` já está pronta no repositório com:
- `site/index.html` → `https://vera-downloader.soluxmart.com/`
- `site/privacy-policy/index.html` → `https://vera-downloader.soluxmart.com/privacy-policy`
- `site/support/index.html` → `https://vera-downloader.soluxmart.com/support`
- `site/_headers` → cabeçalhos de segurança HTTP

### Passo a passo (100% gratuito, sem afetar o site principal `soluxmart.com`)
1. Faça **commit e push** dos arquivos novos (`site/`, `PRIVACY_POLICY.md`, etc.) para a branch `main` de `JohnSalazar/vera-downloader`.
2. Acesse o painel da **Cloudflare** (`https://dash.cloudflare.com`) → menu lateral **Workers & Pages** → **Create** → aba **Pages** → **Connect to Git**.
3. Selecione o repositório **`JohnSalazar/vera-downloader`** e clique em **Begin setup**.
4. Configure exatamente assim:
   - **Project name:** `vera-downloader-site`
   - **Production branch:** `main`
   - **Framework preset:** `None`
   - **Build command:** *(deixe em branco)*
   - **Build output directory:** `site`
5. Clique em **Save and Deploy** (leva ~15 segundos).
6. Na página do projeto recém-criado, abra a aba **Custom domains** → **Set up a custom domain**:
   - Digite: `vera-downloader.soluxmart.com`
   - Clique em **Continue** → **Activate domain**.
   - Como `soluxmart.com` já está na sua conta Cloudflare, o registro DNS (`CNAME`) e o certificado SSL/HTTPS são configurados automaticamente em cerca de 1 minuto.
7. Teste abrindo no navegador:
   - `https://vera-downloader.soluxmart.com/privacy-policy`
   - `https://vera-downloader.soluxmart.com/support`

---

## 2. Formulário "Segurança dos dados" (Data safety) na Google Play Console

### Etapa 1 — Visão geral da coleta e segurança

| Pergunta no Play Console | Resposta exata | Motivo no código (`v1.0.1`) |
|---|---|---|
| **O app coleta ou compartilha algum dos tipos de dados do usuário obrigatórios?** | **Sim** | O app não tem servidor próprio, conta, anúncios nem analytics, mas ao resolver URLs públicas informadas pelo usuário envia a URL (e IP da conexão HTTPS) para serviços/APIs externas de terceiros para obter os arquivos de mídia. Declarar **Sim** com processamento efêmero garante coerência com a inspeção de rede da Google Play. |
| **Todos os dados do usuário coletados pelo app são criptografados em trânsito?** | **Sim** | `android:usesCleartextTraffic="false"` em [AndroidManifest.xml](../../app/src/main/AndroidManifest.xml#L33) e conexões exclusivamente via `https://`. |
| **O app oferece um método para os usuários criarem uma conta?** | **Não** | Não há cadastro, login ou conta de usuário. |
| **Você oferece uma maneira para os usuários solicitarem a exclusão dos dados?** | **Sim** → URL: `https://vera-downloader.soluxmart.com/support` *(ou **Não**, já que não há servidor próprio do desenvolvedor; informar a URL de suporte é aceito e transparente)* | Todos os dados do app ficam localmente no dispositivo e o usuário pode excluí-los no Histórico/Configurações; e-mails de suporte podem ser excluídos via `support@soluxmart.com`. |

---

### Etapa 2 — Tipos de dados

Marque **apenas** o item abaixo:

- **Atividade no app → Outras ações** *(URLs públicas enviadas sob demanda para resolução de mídia)*:
  - **Coletado:** Sim
  - **Compartilhado:** Sim *(com serviços externos de resolução de mídia consultados para cumprir o pedido do usuário)*
  - **Esses dados são processados de forma temporária (efêmera)?** **Sim**
  - **Obrigatório ou opcional?** **Opcional** *(enviado somente quando o usuário cola/compartilha um link)*
  - **Finalidade:** marque **apenas** **Funcionalidade do app** (*App functionality*). Desmarque Análises, Publicidade, Personalização, Prevenção a fraudes e Gerenciamento de conta.

**Todos os demais tipos de dados:** marcar **Não** (Localização, Informações pessoais, Informações financeiras, Saúde, Mensagens, Fotos e vídeos, Áudio, Arquivos e documentos, Contatos, Calendário, Logs de falhas/desempenho e IDs de dispositivo).

*(Observação sobre o formulário "Enviar feedback": ele apenas abre o aplicativo de e-mail do próprio usuário via `Intent.ACTION_SENDTO` com `mailto:support@soluxmart.com`; segundo a política de Data safety do Google Play, envios iniciados pelo usuário em um app externo do sistema não contam como coleta automática do app.)*

---

## 3. Demais seções de "Conteúdo do app" (`App content`) na Play Console

| Seção | O que preencher |
|---|---|
| **Política de privacidade** | `https://vera-downloader.soluxmart.com/privacy-policy` |
| **Acesso ao app** | **Todas as funcionalidades estão disponíveis sem acesso especial** (não exige login) |
| **Anúncios** | **Não, meu app não contém anúncios** |
| **Classificação de conteúdo** | Preencher questionário IARC como utilitário de mídia sem conteúdo próprio, sem chat/rede social e sem compras reais |
| **Público-alvo** | **13 anos ou mais** (ou **18+**) |
| **Apps de notícias / Saúde / Governo / Finanças** | **Não** |
| **Detalhes de contato na ficha da loja** | E-mail: `support@soluxmart.com` · Site: `https://vera-downloader.soluxmart.com` |

### Declarações de Foreground Service (`App content → Foreground service permissions`)
1. **`FOREGROUND_SERVICE_DATA_SYNC`** (WorkManager / `DownloadWorker`):
   - **Descrição pronta:** *"Executes user-initiated media file downloads in the background with a visible progress notification and a Cancel action until the file is saved to local device storage."*
   - **Vídeo curto:** grave a tela mostrando o início de um download, a notificação de progresso na barra de status e a conclusão/cancelamento.
2. **`FOREGROUND_SERVICE_SPECIAL_USE`** (atalho flutuante opcional em Ajustes):
   - **Descrição pronta:** *"Optional user-enabled floating shortcut toggled manually in Settings to launch a quick paste-and-download overlay, with a persistent notification and an on-screen REMOVE bar to disable it at any time."*

---

## 4. Checklist técnico antes de clicar em "Enviar para revisão"
- [ ] **Commit e push** de `site/`, `PRIVACY_POLICY.md`, `Feedback.kt` e `play-store-data-safety.md` para `main`.
- [ ] **Cloudflare Pages** conectado à pasta `site` com domínio personalizado `https://vera-downloader.soluxmart.com` ativo e respondendo HTTP 200.
- [ ] **Novo `.aab` assinado** se você quiser que a atualização do e-mail de feedback (`support@soluxmart.com`) já vá dentro do bundle da Play Store (e se a Play Console solicitar **`targetSdk = 36`**, basta pedir que eu atualize e recompile antes de você assinar o `.aab` final).
