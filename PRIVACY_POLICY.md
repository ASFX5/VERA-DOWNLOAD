# Política de Privacidade — Vera Downloader

**Última atualização:** 9 de dezembro de 2026  
**Aplicativo:** Vera Downloader (`com.vera.downloader`)  
**Desenvolvedor / Controlador:** Joao Salazar (SoluxMart)  
**Contato de privacidade e suporte:** [support@soluxmart.com](mailto:support@soluxmart.com)  
**Página oficial:** https://vera-downloader.soluxmart.com/privacy-policy

---

## 1. Visão geral e independência

O **Vera Downloader** é um aplicativo Android independente desenvolvido por **Joao Salazar (SoluxMart)** para analisar links de mídia públicos informados pelo usuário e salvar vídeos, imagens e áudios localmente no dispositivo.

O Vera Downloader **não possui vínculo, parceria, endosso ou afiliação** com nenhuma plataforma de vídeo, rede social ou marca de terceiros. O aplicativo **não exige criação de conta ou login**, **não exibe anúncios** e **não inclui SDKs de analytics, rastreamento publicitário ou telemetria**.

---

## 2. Dados armazenados localmente no dispositivo

Todos os dados operacionais do aplicativo permanecem armazenados localmente no aparelho do usuário:

- **Histórico de downloads (`vera.db`):** URL informada, rótulo da origem, título, autor/criador exibido na mídia, URL da miniatura, tipo de mídia (vídeo, áudio ou imagem), qualidade, tipo MIME, nome do arquivo, URI local no dispositivo, status/progresso, mensagens de erro e data/hora.
- **Preferências do app (`vera_settings`):** idioma selecionado, tema (sistema, claro ou escuro), preferência de qualidade (HD ou Econômica), download somente via Wi-Fi, download automático ao receber links compartilhados e ativação do atalho flutuante opcional.
- **Arquivos salvos:** gravados diretamente nas pastas de mídia do dispositivo (`Movies/Vera Downloader`, `Pictures/Vera Downloader` e `Music/Vera Downloader`), utilizando arquivos temporários no cache interno apenas durante a transferência ou processamento local de áudio/vídeo.
- **Área de transferência (Clipboard):** consultada **exclusivamente** quando você toca em **Colar** na tela inicial ou abre manualmente a janela do atalho flutuante opcional. O app não lê a área de transferência continuamente em segundo plano.

O aplicativo mantém `android:allowBackup="true"` no manifesto Android; caso o backup automático do sistema operacional esteja habilitado no seu aparelho, o próprio Android pode incluir o banco local e as preferências no backup da sua conta do dispositivo.

---

## 3. Comunicações de rede e serviços externos

O desenvolvedor **não opera servidor próprio (backend)** para coletar, armazenar ou criar perfis com os seus downloads. Para executar as ações solicitadas pelo usuário, o aplicativo realiza requisições diretas via **HTTPS** (`usesCleartextTraffic="false"`):

- **Análise de links e download de mídia:** quando você cola ou compartilha uma URL pública, o aplicativo consulta via HTTPS o host de origem informado ou APIs públicas de terceiros necessárias para resolver metadados e links de mídia, e baixa os arquivos e miniaturas das respectivas CDNs. Os servidores remotos envolvidos recebem o endereço IP da conexão, cabeçalhos HTTP padrão e a URL solicitada, de acordo com as políticas de privacidade de cada serviço externo.
- **Verificação de atualizações (Google Play):** ao tocar em **Ajustes → Atualizações → Verificar**, o app utiliza a biblioteca oficial **Google Play In-App Updates** (`com.google.android.play:app-update-ktx`), regida pela Política de Privacidade do Google.
- **Envio voluntário de feedback:** a tela **Enviar feedback** abre o aplicativo de e-mail instalado no seu aparelho (`mailto:support@soluxmart.com`) com um rascunho contendo categoria, mensagem digitada, e-mail de contato opcional, versão do app e informações básicas do dispositivo (fabricante, modelo e versão do Android). Nada é enviado automaticamente sem a sua revisão e confirmação no seu cliente de e-mail.

---

## 4. Permissões do Android utilizadas

- **`INTERNET` e `ACCESS_NETWORK_STATE`:** analisar links, baixar mídia e respeitar a opção "Somente Wi-Fi".
- **`POST_NOTIFICATIONS`:** exibir progresso, conclusão, erro e ação de cancelar downloads.
- **`FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_DATA_SYNC` e `WAKE_LOCK`:** manter downloads ativos em segundo plano com notificação visível via WorkManager.
- **`SYSTEM_ALERT_WINDOW` e `FOREGROUND_SERVICE_SPECIAL_USE`:** utilizados **apenas** quando você ativa manualmente o atalho flutuante opcional nas configurações.
- **`SET_WALLPAPER`:** utilizada **apenas** quando você escolhe aplicar uma imagem baixada como papel de parede.
- **`WRITE_SETTINGS`:** utilizada **apenas** quando você escolhe definir um áudio baixado como toque do celular.
- **`WRITE_EXTERNAL_STORAGE` (somente Android 8–9 / API ≤ 28):** gravar arquivos nas pastas públicas em versões antigas do Android.

---

## 5. Retenção e exclusão de dados

Você tem controle total sobre seus dados:

- **Excluir um item:** toque no ícone de lixeira no **Histórico** para remover o registro e o arquivo baixado (referências legadas marcadas como `LOCAL` removem apenas o item do histórico sem apagar o arquivo original).
- **Limpar concluídos:** use **Limpar concluídos** na tela de **Histórico**.
- **Apagar todos os dados locais:** acesse **Configurações do Android → Apps → Vera Downloader → Armazenamento → Limpar dados** ou desinstale o aplicativo.
- **Solicitações de exclusão ou direitos LGPD (Lei nº 13.709/2018):** caso tenha enviado e-mail de suporte/feedback e deseje exclusão ou esclarecimentos sobre seus dados, escreva para **[support@soluxmart.com](mailto:support@soluxmart.com)** (mais detalhes em https://vera-downloader.soluxmart.com/support).

---

## 6. Privacidade de crianças

O Vera Downloader não é direcionado a menores de 13 anos e não coleta intencionalmente dados pessoais de crianças.

---

## 7. Alterações nesta política

Esta Política de Privacidade pode ser atualizada periodicamente para refletir melhorias do aplicativo ou requisitos regulatórios. A data da última atualização estará sempre indicada no topo da página.

---

# Privacy Policy — Vera Downloader (English)

**Last updated:** December 9, 2026  
**App:** Vera Downloader (`com.vera.downloader`)  
**Developer / Data Controller:** Joao Salazar (SoluxMart)  
**Privacy & Support Contact:** [support@soluxmart.com](mailto:support@soluxmart.com)  
**Official URL:** https://vera-downloader.soluxmart.com/privacy-policy

## 1. Overview and Independence

**Vera Downloader** is an independent Android application developed by **Joao Salazar (SoluxMart)** that parses user-supplied public media links and saves videos, images, and audio locally on the device.

Vera Downloader is **not affiliated with, endorsed by, or connected to** any third-party video platform, social network, or trademark owner. The app **requires no account or login**, **displays no ads**, and **contains no analytics, advertising, or crash-tracking SDKs**.

## 2. Data Stored Locally on Your Device

- **Download history (`vera.db`):** source URL, origin label, title, author handle, thumbnail URL, media type, quality, MIME type, file name, local content URI, download status/progress, error messages, and timestamps.
- **App preferences (`vera_settings`):** language, theme, preferred quality, Wi-Fi-only toggle, auto-download toggle, and optional floating shortcut toggle.
- **Downloaded media files:** stored locally in shared device storage (`Movies/Vera Downloader`, `Pictures/Vera Downloader`, `Music/Vera Downloader`), with temporary processing files removed from app cache after completion.
- **Clipboard:** read **only** when you explicitly tap **Paste** or open the optional floating shortcut window.

Because `android:allowBackup="true"` is set, Android's system backup (if enabled on your device) may back up local app settings and history to your device backup account.

## 3. Network Requests and External Services

The developer does **not** operate a backend server to collect or store user data. All network requests use **HTTPS** (`usesCleartextTraffic="false"`):

- **Link resolution and media downloads:** when you paste or share a public URL, the app connects over HTTPS to the requested media host or external third-party resolution APIs to fetch metadata and media streams, and downloads files/thumbnails from the returned CDNs. Those external servers receive your connection IP address, standard HTTP headers, and the requested URL under their respective privacy policies.
- **Google Play In-App Updates:** checking for updates uses Google's official Play In-App Update library (`com.google.android.play:app-update-ktx`).
- **Voluntary feedback:** opens your own email app (`mailto:support@soluxmart.com`) with an editable draft containing category, message, optional contact email, app version, and device model/Android version. Nothing is sent automatically.

## 4. Android Permissions

- **`INTERNET`, `ACCESS_NETWORK_STATE`:** link parsing, media downloads, and Wi-Fi-only checks.
- **`POST_NOTIFICATIONS`:** download progress, completion, failure, and cancel actions.
- **`FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_DATA_SYNC`, `WAKE_LOCK`:** background downloads via WorkManager.
- **`SYSTEM_ALERT_WINDOW`, `FOREGROUND_SERVICE_SPECIAL_USE`:** optional floating shortcut only when explicitly enabled by the user.
- **`SET_WALLPAPER`, `WRITE_SETTINGS`:** only when you explicitly apply a downloaded image as wallpaper or audio as ringtone.
- **`WRITE_EXTERNAL_STORAGE` (Android 8–9 / API ≤ 28 only):** saving files to public media folders on legacy Android versions.

## 5. Data Deletion and User Control

You can delete individual entries or clear completed items in **History**, erase all local app data via **Android Settings → Apps → Vera Downloader → Storage → Clear data**, or uninstall the app. To request deletion of any support email you sent us, contact **[support@soluxmart.com](mailto:support@soluxmart.com)** or visit https://vera-downloader.soluxmart.com/support.

## 6. Children's Privacy

Vera Downloader is not directed to children under 13 and does not knowingly collect personal information from children.

## 7. Changes to This Policy

We may update this Privacy Policy from time to time. The latest revision date is displayed at the top of this page.
