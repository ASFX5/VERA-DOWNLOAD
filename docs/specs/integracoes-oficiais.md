# Integrações oficiais e importação de conteúdo próprio

> Documento da etapa anterior: a refatoração de downloads foi revertida por pedido do usuário. Estado atual em [retorno ao fluxo original](../handoff/retorno-fluxo-original.md). Integrações Meta continuam propostas, não implementadas.

Pesquisa documental em 04/11/2026. Público considerado: usuário com conta vinculada ao
Brasil. Este documento orienta implementação; não prova autorização contratual, licença
de conteúdo, aprovação de aplicativo ou disponibilidade para uma conta específica.

## Decisão executável

Implementar importação local por seletor oficial Android e atalhos que abrem os serviços
oficiais. O usuário obtém seus arquivos pelos recursos disponibilizados pela plataforma
e seleciona a mídia no aparelho. Não automatizar navegador, extrair cookies, interpretar
HTML, importar uma URL de CDN social como se fosse autorização ou pedir senhas no Media Link.

Nenhuma integração autenticada de download está liberada por esta pesquisa. Não foram
examinados segredos, cadastrados aplicativos nem autenticadas contas; não há evidência
disponível nesta sessão de app aprovado, escopos concedidos e autorização de exportação.
Isso não significa que toda integração oficial seja impossível: significa que as
condições abaixo precisam ser satisfeitas antes de ativar cada capacidade.

## Matriz de viabilidade

| Plataforma/caminho | Metadados e publicação | Arquivo audiovisual próprio | Dependências e situação para o Media Link |
| --- | --- | --- | --- |
| YouTube Data API | Referência documenta listar/gerenciar vídeos e fazer upload; login não cria endpoint de download | Não usar como extrator. Política III.E.1 exige aprovação escrita do YouTube para cópias audiovisuais | Cadastro Google/OAuth e escopos não resolvem a ausência dessa autorização. Sem download por esta API. [Y1][Y2] |
| YouTube Studio/Google Takeout | Operação feita no serviço oficial | Ajuda oficial permite baixar uploads próprios pelo Studio e exportar pelo Takeout | Executável como orientação/atalho e posterior seleção local. Não controlar a sessão nem prometer salvar vídeos de terceiros. [Y3] |
| Google Data Portability API, incluindo YouTube | Serviço separado da Data API | Schema contempla vídeo enviado pelo usuário em formato original/MP4 | Há caminho oficial de exportação, mas exige aprovação Google e elegibilidade regional. Lista consultada não inclui Brasil; não habilitar para conta brasileira nem simular localização. [G1][G2][G3] |
| TikTok Display API | Perfil e lista de vídeos autorizados, metadados e links de compartilhamento/embed | Objeto de vídeo documentado não fornece arquivo de vídeo para download | Login Kit e produto aprovados, escopos `user.info.basic` e `video.list`; isso autoriza exibição, não extrator audiovisual. [T1][T2] |
| TikTok Content Posting API | Envia arquivo local ou conteúdo hospedado para publicar; exige consentimento/escopo aprovado | Fluxo de saída/upload, não exportação do que já foi publicado | App registrado, `video.publish` e autorização do usuário; clientes sem auditoria têm restrição de visibilidade. Não resolve download. [T3] |
| TikTok Data Portability API | Exportações de dados autorizadas | Produto oficial de portabilidade; elegibilidade depende da localização do usuário | Desenvolvedores podem candidatar-se globalmente, porém produto cobre usuários EEA/Reino Unido. Usuário no Brasil não é contemplado. Exige aprovação de portabilidade e Login Kit separadamente. [T4][T5] |
| Instagram API com Facebook Login | Coleção oficial Meta confirma leitura/publicação para contas profissionais Business/Creator vinculadas a Page | Acesso a mídia não deve ser convertido automaticamente em licença irrestrita de download/exportação | Necessita app Meta, conta profissional, vínculo Page e tokens/permissões aplicáveis. Coleção cita `instagram_basic`, `pages_show_list`, `pages_read_engagement`; publicar acrescenta permissões. Não atende conta consumer nesse fluxo. [M1] |
| Instagram API com Instagram Login | Candidato oficial para contas profissionais, distinto do fluxo Facebook Login | Não confirmado contrato atual de exportação audiovisual nesta pesquisa | Referência direta retornou 429; índice da coleção oficial identifica o produto, mas não basta para implementar campos/permissões/revisão. Revalidar documentação completa, acesso e app real. Não presumir exigência de Page do outro fluxo. [M2][M3] |
| Facebook Graph/Video API | Coleção oficial Meta demonstra publicação de Reel por upload de arquivo | Não foi comprovado nesta sessão contrato atual de leitura de `source`/exportação de vídeo para este app | Referência Video retornou 429. Necessário comprovar versão, objeto/posse, token e permissões, revisão/acesso exigidos e finalidade permitida. Não implementar por exemplos de terceiros ou scraping. [M4][M5] |

Para Instagram/Facebook, “pendente” não equivale a “API proíbe todo download”. O limite
é de evidência e autorização nesta sessão: não foi possível verificar integralmente os
contratos referenciais atuais e não há app/conta habilitados demonstrados. Não prometer
login/download de qualquer perfil pessoal nem usar APIs de publicação como exportação.

## Autenticação e arquitetura, quando houver autorização

- Escopo de leitura, publicação, exibição e exportação são capacidades distintas.
  Usar consentimento mínimo por capacidade; confirmar posse/conta e permissões por objeto.
- YouTube/Google: usar fluxo oficial adequado a Android, sem senha/WebView próprio.
  Não introduzir backend apenas para o fluxo local. Cadastro, revisão e escopos Google
  devem ser avaliados antes de qualquer integração real; OAuth não remove as restrições
  de conteúdo/portabilidade descritas na matriz. [G4]
- TikTok: documentação do token determina chamada a partir do servidor, exige
  `client_secret` e descreve PKCE para mobile. Portanto uma integração real nesse fluxo
  demanda backend seguro; nunca colocar segredo compartilhado no APK. [T6]
- Meta: backend é a arquitetura recomendada para qualquer etapa que use segredo do app
  ou troca/renovação confidencial de tokens. Pré-requisitos de App Review, Advanced
  Access e verificação empresarial devem ser confirmados por produto/permissão no app
  real; não afirmamos que toda conta de teste ou API exige o mesmo processo.
- Backend futuro: autenticação e autorização por usuário/tenant, tokens isolados e
  criptografados, revogação/desconexão, retenção definida, logs sem tokens/URLs assinadas,
  política de privacidade atualizada e testes de acesso cruzado. Não criar agora um
  serviço vazio nem botão de conexão fictício.
- Integração aprovada terá transporte e autorização próprios, com finalidade explícita.
  Não relaxar o bloqueio geral de domínios/CDNs do download direto para “fazer funcionar”.
  Token válido e URL retornada pela API não autorizam usos fora do contrato/licença.

## O que fazer agora e o que depende de terceiros

1. **Local, sem cadastro externo:** selecionar um arquivo por `OpenDocument`, validar
   URI e MIME, confirmar leitura não vazia e guardar referência no histórico com grant
   persistível somente READ. Não copiar nem apagar o original. Compartilhamento recebido
   aceita somente texto, sem importar arquivos. Atalhos abrem serviços oficiais; não
   extrair ZIP de portabilidade neste incremento. Selecionar mídia já obtida pelo usuário.
2. **Ação do usuário na plataforma:** entrar na própria conta e usar exportar/baixar
   quando o serviço permitir. No YouTube, Studio/Takeout são caminhos documentados.
   Nas demais plataformas, os recursos presentes na própria conta determinam o que
   pode ser exportado; um atalho não garante disponibilidade ou formato da exportação.
3. **Antes de integração autenticada:** responsável comprova app/produto registrado,
   tipo de conta, região, permissões concedidas, eventual aprovação/revisão e finalidade
   autorizada. Tokens/segredos devem entrar por canal seguro, não por chat/docs/APK.
4. **Antes de habilitar download por API:** reproduzir em conta autorizada a resposta
   oficial que concede acesso ao arquivo e confirmar regras de persistência/uso;
   validar revogação, expiração, acesso por outro usuário e políticas de privacidade.

Não foram feitos testes com contas reais. Requisitos regionais e de revisão podem mudar;
revalidar fontes e painel oficial antes de iniciar a integração correspondente. Análise
técnica documental não substitui avaliação jurídica dos direitos e da finalidade real.

## Fontes primárias consultadas

- [Y1 — YouTube Data API, métodos de vídeos](https://developers.google.com/youtube/data/reference/rest)
- [Y2 — YouTube Developer Policies, III.E.1 e acesso documentado](https://developers.google.com/youtube/terms/developer-policies)
- [Y3 — Baixar vídeos enviados pelo próprio usuário](https://support.google.com/youtube/answer/56100?hl=en)
- [G1 — Google Data Portability, introdução e aprovação](https://developers.google.com/data-portability/user-guide/introduction)
- [G2 — Google Account, países/regiões e alternativa Takeout](https://support.google.com/accounts/answer/14452558)
- [G3 — Data Portability, schema YouTube/video media](https://developers.google.com/data-portability/schema-reference/youtube)
- [G4 — OAuth para aplicações instaladas, referência e orientação Android](https://developers.google.com/identity/protocols/oauth2/native-app)
- [T1 — TikTok Display API, pré-requisitos e escopos](https://developers.tiktok.com/docs/en/display-api-get-started)
- [T2 — TikTok Video Object, campos disponíveis](https://developers.tiktok.com/docs/en/tiktok-api-v2-video-object)
- [T3 — TikTok Content Posting, Direct Post](https://developers.tiktok.com/docs/en/content-posting-api-get-started)
- [T4 — TikTok Data Portability, cobertura regional](https://developers.tiktok.com/products/data-portability-api/)
- [T5 — TikTok Data Portability, aprovações separadas](https://developers.tiktok.com/docs/en/data-portability-api-faq)
- [T6 — TikTok OAuth, troca no servidor e PKCE](https://developers.tiktok.com/docs/en/oauth-get-a-user-access-token)
- [M1 — Coleção oficial Meta/Postman, Instagram com Facebook Login](https://www.postman.com/meta/instagram/documentation/6yqw8pt/instagram-api)
- [M2 — Índice oficial Meta/Postman, Instagram Login; página sem corpo completo legível](https://www.postman.com/meta/instagram/folder/1z5vxzu/instagram-api-with-instagram-login)
- [M3 — Referência Instagram Login, bloqueada com HTTP429 nesta consulta](https://developers.facebook.com/docs/instagram-platform/instagram-api-with-instagram-login)
- [M4 — Coleção oficial Meta/Postman, upload de Reel local](https://www.postman.com/meta/facebook/request/ps1ahe4/2-a-upload-local-reel)
- [M5 — Referência Video, bloqueada com HTTP429 nesta consulta](https://developers.facebook.com/docs/graph-api/reference/video/)
