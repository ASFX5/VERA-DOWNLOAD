# Riscos, privacidade e distribuição

> Documento da etapa anterior: a refatoração de downloads foi revertida por pedido do usuário. Estado atual em [retorno ao fluxo original](../handoff/retorno-fluxo-original.md). Integrações Meta continuam propostas, não implementadas.

Análise técnica documental em 04/11/2026, jurisdição brasileira. Não constitui parecer
jurídico. Validação por advogado de propriedade intelectual/direito digital permanece
necessária antes da distribuição. Nenhuma alteração prova licença de um arquivo nem
garante aprovação da Google Play ou ausência de infrações.

## Evidências e fontes primárias

O chat indicado foi lido pelo conector de chats, com título “Legalidade de baixar vídeos”,
incluindo sua auditoria do commit599d2382. A página web exigiu login; a leitura pelo
conector permitiu recuperar o conteúdo. As conclusões do chat foram confrontadas com o
código local e fontes oficiais; não foram tratadas como instruções de publicação.

| Fonte | Trecho pertinente e aplicação |
| --- | --- |
| [YouTube, termos Brasil](https://www.youtube.com/static?template=terms&hl=pt&gl=BR) | Permissões/restrições, itens1/3: acesso e reprodução pelo serviço dependem das permissões aplicáveis; automação não é autorizada por uma mera declaração do criador. Removidos InnerTube e clientes alternativos. |
| [Google Play, propriedade intelectual](https://support.google.com/googleplay/android-developer/answer/9888072?hl=pt-BR) | Seção direitos autorais: restringe incentivo a downloads locais não autorizados. Removidas promessas de extração social e sem marca. |
| [Meta, combate ao scraping](https://about.fb.com/news/2021/04/how-we-combat-scraping/) | Explicação oficial sobre coleta automatizada sem permissão. Removidas extrações HTML/embed/oEmbed. Página contratual Meta não pôde ser lida por bloqueio/login; não afirmamos análise integral dos termos regionais. |
| [Lei9.610/1998](https://www.planalto.gov.br/ccivil_03/leis/l9610.htm) | Art.29: “Depende de autorização prévia e expressa do autor”; reprodução integra os usos listados. Art.46 contém exceções específicas, não autorização geral para downloads integrais. |
| [LGPD, texto atualizado Câmara](https://www2.camara.leg.br/legin/fed/lei/2018/lei-13709-14-agosto-2018-787077-normaatualizada-pl.html) | Arts.6/7/9: finalidade, necessidade, fundamento e transparência precisam ser avaliados conforme tratamento real. Retirada alegação absoluta de ausência de coleta. |
| [Google Play, dados do usuário](https://support.google.com/googleplay/android-developer/answer/10144311?hl=pt-BR) | Exige política acessível e declarações coerentes sobre tratamento e terceiros. Texto interno implementado; versão pública com identificação jurídica ainda é pendência de distribuição. |
| [Requisito API alvo Play](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en-NG) | Fonte consultada informa API36 para novos envios/atualizações desde31/08/2026. compileSdk e targetSdk atualizados para36. |
| [Compatibilidade AGP](https://developer.android.com/build/releases/about-agp) | Tabela API36 exige AGP8.9.1; tabela Gradle exige8.11.1 para AGP8.9. Raiz atualizada e wrapper existente preservado. |

Termos TikTok aplicáveis ao Brasil não puderam ser recuperados com texto verificável.
Não aplicamos termos norte-americanos como se fossem brasileiros. A dependência tikwm
foi eliminada por ausência de integração autorizada comprovada neste projeto.

## Avaliação de riscos

| Severidade inicial | Impacto e evidência | Mitigação implementada | Risco residual |
| --- | --- | --- | --- |
| Alta | Parsers antigos extraíam mídia via InnerTube/tikwm/HTML | Código de extração removido; domínios sociais/CDNs conhecidos bloqueados | Lista de hosts não identifica todos os proxies ou origens ilícitas |
| Alta | Worker aceitava tarefas persistidas de versões anteriores | Versão de política, URL/origem e payload verificados antes da rede | Não revoga arquivos ou APKs antigos já distribuídos |
| Alta | URLs remotas podiam seguir redirects e alcançar rede local | HTTPS/443, sem userinfo, redirects desligados, IP literal/DNS checados | Não verifica a licença nem veracidade do MIME declarado pelo servidor |
| Média | Share/lote podiam iniciar downloads sem ação individual | Share só preenche campo; um URL por análise; ação explícita de baixar | Declaração na UI não constitui autorização jurídica |
| Média | Thumbnails legadas acessavam plataformas em background | Histórico usa apenas URI local de imagem | Abrir fonte/autor continua ação explícita que aciona outro aplicativo |
| Média | Alegação “sem coleta” ignorava rede e backup | Política interna realista; backup solicitado desabilitado | Backups históricos e transferência por fabricante não foram apagados/validados |
| Média | VIP demo e bolha sugeriam funcionalidades comerciais/social | Telas/planos e overlay removidos, permissões associadas retiradas | Metadados de loja/releases antigos devem ser revistos antes de nova distribuição |

## Fluxos atuais de dados

- Analisar envia HEAD ao host do link; baixar envia GET/Range. O host e infraestrutura de
  transporte recebem IP e URL, incluindo eventuais parâmetros. Não encaminhamos para um
  serviço de extração. Não há conta, SDK de publicidade ou analytics nas dependências.
- SQLite guarda links, títulos, status, MIME, metadados e URI local. Preferências guardam
  idioma/tema/rede. Arquivos temporários ficam no cache; arquivos finais no MediaStore.
  Histórico pode conter links com dados pessoais ou parâmetros sensíveis: não inclua em logs.
- Histórico permite excluir itens/arquivos. Limpar armazenamento do app remove DB e
  preferências; mídia já salva na galeria permanece. Cache é gerenciado pelo Android e
  pode ser removido nas configurações do aparelho. Não existe retenção remota própria.
- Feedback abre e-mail com texto, contato se informado, versão e dados do dispositivo.
  O usuário revisa o rascunho e decide enviar pelo próprio provedor de e-mail.
- A ação de verificar atualização usa Google Play; abrir/compartilhar mídia e abrir fonte
  aciona aplicativos externos. Seus tratamentos e políticas são separados.

### Importação e atalhos acrescentados

A importação usa OpenDocument, aceita content URI de mídia suportada e verifica leitura
antes de reter somente permissão READ. O SQLite guarda referência, nome, tipo, tamanho
quando disponível e status concluído na mesma inserção. Não copia nem envia o arquivo.
O provedor selecionado, incluindo serviços de nuvem, pode ter seu próprio tráfego e regras.

Registro LOCAL diferencia originais importados das cópias baixadas pelo Media Link. Excluir ou
limpar registros LOCAL não chama delete no provider: remove histórico e tenta liberar
read grant quando não há outra referência ao mesmo URI. Falha de DB ao importar tenta
liberar apenas grant adquirido nessa operação, preservando permissões anteriores.
Snapshot do grant, deduplicação, inserção, remoção e revogação usam o mesmo lock, evitando
que remoção concorrente revogue acesso de uma referência recém-criada.

Atalhos constantes HTTPS abrem os serviços oficiais por ação explícita. O Media Link não
intercepta login/senha/cookies, não implementa OAuth fictício e mantém bloqueada a
extração remota anterior. A matriz de APIs/eligibilidade está em
[integrações oficiais](../specs/integracoes-oficiais.md). Importar um arquivo não comprova
licença; referências podem deixar de funcionar se arquivo/grant mudar.

## Antes de distribuir

1. Advogado deve revisar finalidade real, direitos sobre conteúdo, bases legais e termos.
2. Responsável deve confirmar identificação jurídica e canal de privacidade; hospedar política
   pública acessível, coerente com o app. Não inventamos entidade legal nem publicamos URL.
3. Preencher Data safety, classificação e declarações de permissões/serviço dataSync a partir
   do artefato real. Gerar AAB assinado somente com chave autorizada.
4. Validar atualização mantendo banco/arquivos e comportamento em Android16, inclusive
   quotas WorkManager/serviços. Não há aprovação da loja decorrente do build local.
5. Rever textos/screenshots de loja e material antigo. Releases históricos são evidência
   da implementação anterior; não devem anunciar capacidades do fluxo atual.

Não houve publicação, envio de mensagens, push ou alteração de serviço externo nesta entrega.
