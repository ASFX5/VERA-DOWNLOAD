# Entrega da adequação de downloads

> Documento da etapa anterior: a refatoração de downloads foi revertida por pedido do usuário. Estado atual em [retorno ao fluxo original](retorno-fluxo-original.md). Integrações Meta continuam propostas, não implementadas.

> Registro da etapa anterior. O fluxo e artefatos locais foram ampliados na etapa
> [importação e atalhos](importacao-e-atalhos.md); o checksum abaixo é histórico.

**Verificado com ressalvas — 04/11/2026.** Extração social foi substituída por arquivos
HTTPS diretos autorizados; traduções corrigidas. A entrega reduz superfícies de risco,
sem garantir licenciamento de conteúdo, conformidade absoluta ou aprovação da loja.

## Escopo implementado

- Chat fornecido lido integralmente pelo conector, inclusive auditoria e discussão anterior.
- Eliminados InnerTube/clientes alternativos, tikwm, scraping/embed/oEmbed Meta.
- Política compartilhada em parser, enqueue e Worker: HTTPS/443, sem userinfo/fragment,
  domínios sociais/CDNs conhecidos negados, faixas locais/reservadas contempladas pela política negadas, redirects
  desligados, MIME permitido e consistente entre análise e transferência.
- Worker rejeita versão de política legada antes da rede; não executa conversão/mux/slideshow.
- Um arquivo por análise; Share só preenche campo. Removidos lote inicial e automático.
  Baixar/repetir são ações explícitas acompanhadas de declaração de autorização.
- Bolha, componentes/permissões de overlay e planos VIP demonstrativos removidos.
- Histórico/arquivos preservados; nenhuma migração destrutiva. Miniaturas apenas locais.
  Cards mostram host de origem/formato, sem rótulos internos UNKNOWN/image.
- Política interna sobre rede, histórico, arquivos e feedback; backup solicitado desabilitado.
- Seis passos com IDs estáveis, pt-BR explícito e 30 catálogos atualizados. Abrir/Todos,
  descrições acessíveis dos ícones e tema Claro também localizados no contexto correto.
- API36/AGP8.9.1; Fragment transitivo atualizado de1.1.0 para1.8.9 por constraint, pois
  a dependência Play Update introduzia versão incompatível com Activity Result.
- Lint agora interrompe o build em erros; quatro erros antigos eliminados. Helpers
  órfãos de conversão removidos após leitura integral e busca de callers.

INTENT: código extrai mídias de redes sociais; pedido exige reduzir riscos de infração; README anuncia essa extração. O pedido prevalece: novo fluxo aceitará arquivos HTTPS diretos autorizados.

TWINS: searched seis frases dos passos, campos sem tradução, record.platform/record.kind.lowercase e endpoints dos quatro extratores - found seis passos, Abrir/Todos/Claro, ícones sem localização e dois cards de histórico; corrigidos. Endpoints de extração e cards com metadados crus: zero ocorrências ativas remanescentes. Uso de record.platform em openAuthor permanece apenas para abrir perfil legado por ação explícita.

## Validação observada

| Alegação | Evidência executada |
| --- | --- |
| Compila | assembleDebug, BUILD SUCCESSFUL; APK local gerado |
| Testes JVM | 13 testes, zero falhas/erros: MediaAccess8, ParserChain4, localização1 |
| Catálogos | python -m unittest discover -s tests -v: 2 testes passaram; 30 JSON válidos, IDs/valores obrigatórios, sem duplicatas e sem passos antigos no código |
| Lint | lintDebug com abortOnError=true: zero erros/fatais, 35 avisos restantes |
| Cobertura de linhas | MediaAccess.kt64/64, Core.kt28/28 (Http/LinkDetector), Parsers.kt19/19; cada arquivo acima da meta90% |
| Cobertura de ramos | MediaAccess153/172; Core26/32; Parsers13/16; total192/220 =87,3% |
| UI em inglês | Home e ajuda: seis passos comparados aos catálogos; preview, ações e descrições acessíveis observados |
| UI em português | Troca de idioma aplicada; três passos da ajuda comparados exatamente ao catálogo em runtime; configurações e política observadas |
| Transferência real | HEAD/preview e download de screens/home.png do próprio repositório; MediaStore registrou PNG de62.445bytes em Pictures/Media Link; Histórico marcou concluído |
| APK final | Os30 catálogos dentro do APK foram comparados ao código-fonte; todos iguais, incluindo tema Light. Atualização do APK no AVD preservou registro concluído, arquivo e idioma pt-BR; cards finais exibiram host e PNG, sem UNKNOWN |
| Segurança | Rafael revisou origens, redirects, DNS, worker legado, thumbnails e texto de privacidade; nenhum novo bypass concreto encontrado no fluxo ativo |
| Integridade | git diff --check sem erros; sem commit, push ou publicação |

Cobertura **não é global**: não inclui toda UI, ciclo Android/WorkManager, SQLite ou código
legado. I18n teve teste de resolução/fallback e verificação real dos assets em UI, sem
percentual global próprio. Os testes de parser usam transporte simulado para erros e
plataformas bloqueadas; a transferência PNG acima foi feita realmente no emulador.

Comando completo validado nesta máquina:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-17.0.21.21-hotspot'
.\gradlew.bat :app:assembleDebug :app:lintDebug :app:testDebugUnitTest :app:mediaCoverage --no-daemon --console=plain '-Pkotlin.compiler.execution.strategy=in-process' --max-workers=2 '-Dorg.gradle.jvmargs=-Xmx1536m -Dfile.encoding=UTF-8'
python -m unittest discover -s tests -v
git -c core.safecrlf=false diff --check
```

A configuração de execução in-process evitou falha de inicialização do daemon Kotlin
neste ambiente com RAM disputada. O relatório Jacoco inicialmente tinha dependências
implícitas por apontar a árvore inteira de build; passou após indicar o arquivo exec
específico. O lint antigo retornava sucesso apesar de erros porque abortOnError=false;
isso foi corrigido. Teste de catálogos distingue IDs simbólicos de chaves-frase: “Abrir”
pode legitimamente ser igual em português e espanhol, sem indicar tradução ausente.

## Artefatos locais

- APK de **depuração**, sem publicação: app/build/outputs/apk/debug/app-debug.apk.
  Tamanho:19.024.304bytes. SHA-256:946AD58F9EA995927A89964A8F6C1D433A61246836BF239EB585C1CC244BB273.
- Testes: app/build/reports/tests/testDebugUnitTest/index.html.
- Cobertura: app/build/reports/jacoco/mediaCoverage/html/index.html.
- Lint: app/build/reports/lint-results-debug.html.
- XML/screenshots de QA: app/build/qa/, incluindo home-en, howto-en, howto-pt,
  direct-preview e histórico. Artefatos sob build são gerados e ignorados pelo Git.
- Fontes e riscos: [privacidade e conformidade](../operations/privacidade-e-conformidade.md).
- Requisitos/decisão: [PRD](../01-prd.md); setup/uso: [README](../../README.md).

## Ressalvas e próxima etapa

1. Advogado deve validar modelo de uso/licenças, termos e privacidade. Identificação do
   responsável, política pública e Data safety reais continuam pendências de distribuição.
   Termos regionais TikTok e contrato Meta não foram integralmente recuperados.
2. QA foi em AVD **próprio**, API35; não em Android16/API36 nem aparelho físico. Validar
   quotas WorkManager, segundo plano, cancelamento e migração com banco legado real em
   ambiente de teste. Não usamos AVD de outro projeto ou dados pessoais reais.
3. Revisão automática bloqueou teste de compartilhamento de link social por ADB, sem
   informar razão específica. Não repetimos essa ação. Bloqueio social foi exercitado
   por testes JVM; esse smoke Android específico permanece não verificado.
4. Digitação longa automatizada via ADB perdeu caracteres durante o smoke; entrada foi
   concluída em segmentos e conferida antes da análise. Causa não determinada; digitação
   rápida/cola em aparelho real permanece item de QA, sem atribuir causa ao app sem prova.
5. Traduções não tiveram revisão por falantes nativos ou advogado em cada idioma. Avisos
   lint remanescentes incluem APIs obsoletas e atualizações sugeridas; não houve auditoria
   completa de CVEs de todas as dependências.
6. APK debug não substitui APK assinado por chave diferente. **Não desinstale versão com
   dados importantes para forçar instalação.** Atualização preservando dados requer mesma
   assinatura e validação específica. APK v1.0.0 antigo já distribuído não foi alterado.
7. Blocklist/MIME/declaração não comprovam licença, não detectam todos os proxies e não
   tornam lícito um arquivo ilícito re-hospedado. Backups históricos não foram apagados;
   transferência por fabricantes tem comportamento que requer validação própria.
8. AVD próprio MediaLink_Authorized_API35 encerrado após QA. O log confirmou rejeição de
   angle_indirect e seleção automática GoogleSwiftShader; testes foram funcionais,
   sem benchmark ou alegação de aceleração gráfica por hardware.
9. A revisão automática rejeitou comandos combinados de limpeza e a exclusão de arquivos
   do AVD com “blocked by policy”, sem razão mais específica. Separar as verificações
   de leitura e o encerramento permitiu concluir essas partes. Permanecem arquivos do
   AVD em D:\AndroidAvd\MediaLink_Authorized_API35.avd e respectivo .ini; o emulador está
   parado. Cache Python de teste permanece ignorado no projeto. Não tentamos contornar
   o bloqueio de exclusão por outra ferramenta.

Nenhum deploy, envio externo de mensagem, alteração em loja ou publicação foi realizado.
Artefatos de QA preservados; arquivos temporários de edição removidos. A exceção de
limpeza bloqueada está descrita acima. Nenhum AVD de outro projeto foi encerrado ou alterado.
