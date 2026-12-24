# Cadastro Meta para validar acesso a mídia própria

> Documento da etapa anterior: a refatoração de downloads foi revertida por pedido do usuário. Estado atual em [retorno ao fluxo original](../handoff/retorno-fluxo-original.md). Integrações Meta continuam propostas, não implementadas.

Roteiro preparado em 04/11/2026. Caminho escolhido: **Instagram API com Facebook
Login**, conta profissional vinculada a uma Página. Não misturar com Instagram Login:
é outro fluxo, com escopos diferentes.

Este roteiro prepara cadastro e teste. Não habilita downloads no Media Link nem comprova
licença de exportação. O app atual ainda não possui integração OAuth Meta.

## 1. Preparar conta e Página

- Use o perfil Facebook que administra a Página e uma conta Instagram sua.
- Confirme que o Instagram é Business ou Creator; contas pessoais não atendem esse fluxo.
- Confirme que consegue administrar a Página e alterar suas contas vinculadas.
- Como proteção operacional, ative autenticação de dois fatores.
- Registre apenas os identificadores: nome/ID da Página e usuário Instagram.

Menus abaixo são indicativos: não foram observados em uma sessão autenticada, e a
Meta pode mudar os nomes. Não altere um vínculo existente com outra empresa sem
entender quem administra os ativos.

## 2. Vincular Instagram e Página

1. No Facebook, entre no perfil da Página que será usada.
2. Procure **Configurações > Contas vinculadas > Instagram > Conectar conta**.
3. Entre no Instagram exclusivamente na tela oficial e conclua as confirmações.
4. Alternativa a conferir no aplicativo Instagram: **Editar perfil > Página**,
   selecionando a Página existente que você administra.
5. Confirme nos ajustes de ambos os serviços que aparecem a Página e o Instagram
   esperados. Não confunda vínculo entre perfis na Central de Contas com o vínculo
   da conta profissional à Página exigido por esta API.

Se a Página não aparecer: conferir perfil Facebook usado, acesso à Página,
tipo profissional do Instagram e eventual vínculo com outro portfólio.
Não criar outra Página ou desfazer vínculos como tentativa automática.

## 3. Cadastrar o aplicativo

1. Abra [Meta for Developers](https://developers.facebook.com/) e conclua o cadastro
   de desenvolvedor solicitado pelo próprio painel.
2. Em **Meus aplicativos / My Apps**, procure **Criar aplicativo / Create App**.
3. Nome sugerido: **Media Link**. Informe e-mail de contato que você acompanha.
4. Escolha o caso de uso/produto que disponibilize **Instagram API com Facebook
   Login**. Se o assistente oferecer **Other / Outro > Business / Empresa**, confira
   que essa combinação disponibiliza a API antes de concluir. Não escolher WhatsApp,
   Threads ou somente Instagram Login para seguir este roteiro.
5. Se solicitado, selecione o portfólio empresarial legítimo que administra os ativos.
   Criar portfólio não equivale a concluir verificação empresarial.
6. Mantenha o app em desenvolvimento/teste. Anote **App ID**, produto/caso de uso
   escolhido e versão Graph indicada pelo painel.

Não há cadastro real feito por este documento. Se o assistente apresentar opções
diferentes, conferir essas opções antes de recriar o aplicativo.

## 4. Preparar configurações e papéis

- Confira contato, ícone, domínio/site e os campos exigidos pelo painel.
- Prepare URLs HTTPS públicas para política de privacidade e instruções/callback
  de exclusão. A política deve refletir os dados e a finalidade reais.
- Não invente domínio ou callback OAuth: cadastrar a URL exata somente quando
  tivermos endereço e implementação definidos.
- Na área de papéis/funções do aplicativo, confirme seu perfil como administrador.
  Outros testadores precisam aceitar convite e ter acesso aos ativos utilizados.
- Cadastrar plataforma Android usará o package real e a assinatura da build de teste;
  não copiar hash de assinatura de exemplo. Esses valores serão conferidos na integração.
- **App Secret e tokens são confidenciais**: não enviar por chat, salvar em documentos
  ou embutir no APK. App ID, ID da Página e ID Instagram não são segredos de autenticação.

## 5. Solicitar apenas leitura para o primeiro teste

Na área de permissões do produto/caso de uso, procurar estes escopos:

| Permissão | Finalidade prevista no Media Link |
| --- | --- |
| `pages_show_list` | Permitir selecionar a Página administrada pelo usuário |
| `pages_read_engagement` | Ler os dados da Página necessários ao fluxo e validar o ativo selecionado |
| `instagram_basic` | Ler perfil e mídia da conta profissional vinculada |

São escopos iniciais para leitura do Instagram via Facebook Login, não uma
permissão universal de download. Não pedir `instagram_content_publish`,
`instagram_manage_comments`, `pages_manage_posts`, mensagens ou anúncios para este
objetivo. Não adicionar `business_management` preventivamente: só com necessidade
comprovada pelo endpoint e pela configuração escolhidos.

Verificar no painel o nível de acesso permitido para testes com papéis do app.
Testar a própria conta vem antes da solicitação de acesso público. A concessão
OAuth pelo usuário é uma etapa separada da aprovação da permissão para o aplicativo.

## 6. Validar tecnicamente antes da revisão pública

Esta etapa ainda depende de implementação no Media Link ou de um teste técnico controlado:

1. Fazer login oficial com seu usuário de teste e consentimento mínimo.
2. Confirmar que a API retorna a Página esperada e a conta Instagram vinculada.
3. Listar mídia de autoria/controlada por essa conta, sem buscar perfis arbitrários.
4. Confirmar na documentação atual os campos que entregam o arquivo, expiração,
   condições de persistência e finalidade permitida. Uma URL de mídia, isoladamente,
   não comprova autorização de exportação.
5. Testar desconexão, revogação e isolamento entre usuários.
6. Somente então implementar o download autorizado específico, se permitido.

As três permissões acima não comprovam leitura/exportação dos vídeos publicados
na própria Página Facebook. Essa capacidade precisa de validação separada do objeto
Video e dos tokens/permissões exigidos pela versão Graph escolhida.

## 7. Solicitar acesso para usuários externos

Depois de existir um fluxo funcional, abrir a seção de **App Review / Permissões
e recursos**, ou equivalente do caso de uso:

1. Conferir para cada escopo se atender usuários externos exige **Advanced Access**.
2. Cumprir a verificação empresarial e demais verificações que o painel exigir.
   Não presumir que um app de teste tem os mesmos requisitos de um serviço público.
3. Preparar justificativa individual para cada permissão realmente usada.
4. Gravar demonstração real: login, consentimento, seleção da Página, conta vinculada,
   leitura de mídia própria e uso dentro do Media Link. Mostrar remoção/desconexão quando
   implementadas. Não demonstrar funcionalidade que ainda não existe.
5. Fornecer instruções reproduzíveis e acesso de revisão pelo mecanismo oficial
   indicado pela Meta; não compartilhar sua senha pessoal.
6. Submeter somente depois de resolver os itens pendentes do painel. Publicar/ativar
   produção exige uma decisão própria; não faz parte deste cadastro inicial.

Texto de rascunho, a adaptar apenas ao comportamento realmente implementado:

> O usuário conecta uma conta profissional que administra, seleciona a Página
> vinculada e consulta suas próprias mídias. pages_show_list permite selecionar a
> Página; pages_read_engagement fornece os dados de Página necessários ao fluxo;
> instagram_basic permite consultar o perfil profissional e suas mídias. O uso de
> arquivos será limitado à finalidade confirmada como permitida pela plataforma.

Não omitir intenção de salvar arquivos na submissão se essa for a função solicitada.
Não afirmar que a aplicação apenas exibe conteúdo se também o armazena.

## Ponto de parada e próxima etapa

Concluir agora: vínculo da conta, cadastro do app, produto correto e papéis de teste.
Para continuar, basta informar **App ID**, nomes dos produtos habilitados e quais
dos três escopos aparecem no painel, com seu nível de acesso. Não enviar tokens,
App Secret, senha ou códigos de recuperação.

Depois: implementar/testar login e leitura em desenvolvimento; confirmar autorização
de persistência/exportação; preparar revisão pública somente com fluxo demonstrável.

## Evidência e limitações

A [coleção oficial Meta no Postman](https://www.postman.com/meta/instagram/documentation/6yqw8pt/instagram-api?entity=request-23987686-3fe78620-2258-44b6-893f-42d76c7200d7)
documenta o fluxo profissional com Página, escopos e papéis de teste.
Os detalhes operacionais acima são um roteiro de preparação: não foram observados
no painel do João nem representam aprovação ou requisitos exatos de seu aplicativo.

Referências oficiais para conferir autenticado:

- [Criação de aplicativos](https://developers.facebook.com/docs/apps/create-app/).
- [Instagram API com Facebook Login](https://developers.facebook.com/docs/instagram-platform/instagram-api-with-facebook-login/get-started/).
- [Vincular conta profissional e Página](https://www.facebook.com/help/instagram/570895513091465).
- [Gravações para App Review](https://developers.facebook.com/docs/app-review/submission-guide/screen-recordings/).

Nesta consulta, páginas Meta de criação/API ficaram inacessíveis ou retornaram
HTTP429; a ajuda de vínculo exigiu login. Por isso nomes atuais de menus, exigências
de verificação e regras de exportação precisam ser confirmados no painel antes de
tratar este roteiro como procedimento homologado. Nenhum cadastro, vínculo, concessão
de permissão, autenticação ou submissão foi executado nesta sessão.
