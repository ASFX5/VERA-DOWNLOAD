# Importação e atalhos oficiais — versão1.1.0

> Documento da etapa anterior: a refatoração de downloads foi revertida por pedido do usuário. Estado atual em [retorno ao fluxo original](retorno-fluxo-original.md). Integrações Meta continuam propostas, não implementadas.

**Verificado com ressalvas, 04/11/2026.** Importação por referência e atalhos oficiais
implementados; extração de publicações continua bloqueada. Nenhuma integração OAuth
de download foi habilitada sem comprovação de acesso, contrato e permissões.

## O que mudou

- Home e ajuda oferecem **Importar arquivo**, usando OpenDocument para um vídeo,
  áudio ou imagem por vez, sem permissão ampla de leitura de armazenamento.
- URI content, MIME suportado e leitura são validados; referência e permissão READ
  persistível são retidas. Não há cópia gerenciada ou upload do arquivo importado.
- Metadados opcionais têm fallback, nome limitado a160 caracteres e URI a8192;
  tamanho desconhecido não impede referência. Arquivos vazios/SVG/HTML são rejeitados.
- Registro LOCAL grava DONE, URI e metadados na mesma inserção SQLite. Cancelamento
  e falhas de leitura/grant não criam registro incompleto. URI já registrado deduplica.
- Remover importado preserva original; tenta liberar grant após remover última
  referência ao mesmo URI. Downloads existentes mantêm sua política de exclusão da cópia.
- Aquisição/verificação de grants, deduplicação, inserção e remoção/revogação usam
  o mesmo monitor. Query e leitura do provider permanecem fora do monitor.
- Cinco atalhos HTTPS constantes: YouTube Studio, Google Takeout, TikTok, Instagram,
  Facebook. Abrem o serviço externamente, sem WebView, coleta de senha ou scraping.
- 25 IDs novos e duas descrições atualizadas nos30 idiomas; seis passos antigos
  preservados. Contador, status, origem, ação de remover e privacidade localizados.
- WAV reconhece o MIME Android audio/x-wav, normalizado para audio/wav na classificação
  compartilhada. Header do histórico agora acompanha a navegação “Histórico”.
- versionCode2/versionName1.1.0 distingue esta semântica de dados da versão antiga.
  Não forçar downgrade mantendo registros LOCAL: o código antigo não conhece a
  proteção de originais importados. Atualizações reais exigem mesma assinatura.
- Mockito foi acrescentado **somente a testes**, para simular APIs Android finais;
  nenhuma dependência nova de runtime foi introduzida no APK.

INTENT: o app só aceita links HTTPS diretos; o usuário autorizou importação e atalhos oficiais; o README atual descreve apenas downloads diretos e será atualizado para referências locais sem apagar originais.

## Evidência executada

| Verificação | Resultado observado |
| --- | --- |
| Build final | assembleDebug, versão1.1.0/code2; BUILD SUCCESSFUL |
| Lint bloqueante | abortOnError=true, zero erros/fatais, 35 avisos |
| JVM | 35 testes, zero falhas/erros: LocalImports20, MediaAccess9, destinos1, parser4, I18n1 |
| Catálogos | 2 testes Python passaram; 30 JSON válidos, sem duplicatas/vazios; novos IDs presentes e %d único no contador |
| Concorrência | Dois testes com latches verificam importação-primeiro e remoção-primeiro, sem revogar grant necessário |
| Imagem/áudio/vídeo | PNG62.445bytes, WAV16.044bytes e MP41537bytes selecionados realmente pelo Android; três registros LOCAL/DONE com MIME/kind corretos e source_url=local_uri |
| Reinício | PNG reabriu no visualizador após force-stop/reinício, usando acesso persistido |
| Duplicata | Seleção repetida do PNG manteve um registro LOCAL |
| Exclusão individual | Referência removida, PNG original manteve SHA-256 idêntico |
| Limpeza em lote | Histórico ficou vazio; PNG/WAV/MP4 originais mantiveram tamanho e SHA-256 idênticos |
| Negativos Android | Cancelamento não alterou histórico; PNG vazio e SVG mostraram erro localizado e não criaram registros |
| Idiomas | Fluxo/estados observados em pt-BR e en; rótulos importados/counter sem IDs crus |
| Atalho externo | Botão YouTube Studio despachou abertura para com.android.chrome; nenhum login realizado. Cinco origens HTTPS foram verificadas por teste unitário |
| Atualização APK | Instalação1.1.0 sobre build anterior preservou idioma en e referência importada; imagem abriu novamente |
| Revisões | Rafael: origem/grants/concorrência/credenciais; Iris: SQLite/status/compatibilidade; Davi/Helena: testes e casos adversos; Maya: UX/traduções |

### Cobertura medida

| Fonte/escopo | Linhas | Ramos |
| --- | --- | --- |
| LocalImports.kt |44/44 =100% |49/54 =90,7% |
| MediaAccess.kt |67/67 =100% |155/174 |
| Core.kt, Http/LinkDetector |28/28 =100% |26/32 |
| Parsers.kt |19/19 =100% |13/16 |
| OfficialDestination.kt |7/7 =100% |Sem contador de ramos |

Meta90% de linhas cumprida **por arquivo do escopo medido**. Não é cobertura global:
SQLite/Activity/ViewModel/Compose não têm percentual global instrumentado nesta entrega.
Essas integrações foram verificadas nos fluxos Android acima. Mocks de framework não
substituem provider real: por isso também foram exercitados MediaDocuments e Downloads
DocumentsProvider no emulador. Dois pontos inline de biblioteca aparecem separadamente
no XML Jacoco; não são usados para inflar os165 pontos de código dos cinco arquivos.

## Reprodução e artefatos

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-17.0.21.21-hotspot'
.\gradlew.bat :app:testDebugUnitTest :app:mediaCoverage :app:assembleDebug :app:lintDebug --no-daemon --console=plain '-Pkotlin.compiler.execution.strategy=in-process' --max-workers=2 '-Dorg.gradle.jvmargs=-Xmx1536m -Dfile.encoding=UTF-8'
python -m unittest discover -s tests -v
git -c core.safecrlf=false diff --check
```

- APK debug: app/build/outputs/apk/debug/app-debug.apk.
  Tamanho:18.429.575bytes. SHA-256:83571B9299BD30CD97E887979124BCB419ED0999732778E101707D92C60E5331.
- Relatórios: app/build/reports/tests/testDebugUnitTest, reports/jacoco/mediaCoverage,
  reports/lint-results-debug.html.
- XML/fixture/screenshot/hashes: app/build/qa-import. PNG do próprio repositório;
  áudio silencioso gerado localmente e vídeo preto gerado pelo FFmpeg instalado.
  Nenhum conteúdo pessoal, vídeo social ou conta real foi usado no smoke.
- Fontes/limites de APIs: [matriz oficial](../specs/integracoes-oficiais.md).
- Decisão e critérios: [especificação](../specs/importacao-e-atalhos.md).
- Privacidade: [operações](../operations/privacidade-e-conformidade.md); uso: [README](../../README.md).

TWINS: searched takePersistableUriPermission/releasePersistableUriPermission/resolver.delete e MIME WAV - aquisição e revogação ativas concentradas em LocalImports; exclusão individual e lote usam o mesmo helper; normalização compartilhada entre importação e transporte. Concorrência e alias WAV ganharam regressões.

## Ressalvas e próxima etapa

1. Autenticação por APIs depende de app registrado, conta/tipo/região elegíveis,
   permissões/revisão e método de exportação comprovado. A matriz registra ausência
   de elegibilidade brasileira nos produtos de portabilidade pesquisados e limites
   de evidência Meta por429. Não há botão de conexão fictício ou segredo no APK.
2. Importar não comprova licença. Arquivo movido/removido, provider indisponível ou
   grant revogado pode invalidar referência. Deduplicação é por URI, não por conteúdo
   ou equivalência entre URIs de providers diferentes; referência não é backup.
3. Android e SQLite não compartilham transação: morte do processo entre aquisição do
   grant e INSERT pode deixar permissão órfã, sem registro incompleto. Não há rotina
   de reconciliação inicial; rollback normal tenta liberar apenas grant novo.
4. QA funcional em AVD próprio API35, 2048MB. angle_indirect foi rejeitado pelo emulador,
   com seleção automática GoogleSwiftShader. Houve ANR do SystemUI durante inicialização,
   resolvido escolhendo Wait; host tinha cerca de1,1GB livre nesse momento. Não atribuir
   causa ao app nem inferir desempenho de hardware. Dumps em transições exigiram retry
   limitado, sem reaproveitar XML antigo. Android16/API36 e aparelho físico não testados.
5. Traduções sem revisão de falantes nativos ou jurídica por idioma. Avisos lint e
   auditoria completa de CVEs continuam fora do gate executado; não se afirma publicação pronta.
6. Não houve publicação, push, registro de app externo, login em conta ou cobrança.
   APK debug não substitui instalação com outra assinatura; não desinstalar app com
   dados importantes para forçar instalação. Revisão jurídica/política pública/Data safety
   e QA Android16 continuam necessários antes de distribuir.

Próxima etapa técnica: testar o APK no aparelho de destino e validar Android16. Integração
autenticada só deve começar depois da comprovação dos pré-requisitos da plataforma escolhida.

AVD próprio encerrado após QA; arquivos do AVD e evidências sob app/build foram retidos
para reprodução. Nenhum AVD de outro projeto foi iniciado, encerrado ou alterado.
