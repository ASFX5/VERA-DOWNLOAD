# Retorno ao fluxo original com tradução dos passos

> Encerramento funcional confirmado pelo usuário em05/11/2026. Emulador encerrado;
> veja a seção final para limpeza e autorização de envio ao GitHub.

Pedido: restaurar o comportamento anterior à refatoração e traduzir as seis frases
das telas inicial e Como baixar. Base: commit `599d238`.

## Escopo e plano

- [x] Preservar snapshot da refatoração e APK1.1.0 antes de substituir arquivos.
- [x] Restaurar parsers, fila/downloads, helpers, overlay, telas e manifesto antigos.
- [x] Preservar compatibilidade dos registros LOCAL sem apagar os originais.
- [x] Traduzir os seis passos com chaves estáveis, incluindo português.
- [x] Compilar, testar e verificar o APK instalado no AVD do Media Link.
- [x] Registrar resultado real e deixar emulador visível para teste do usuário.

INTENT: a versão1.1 aceita arquivos diretos/importação; o usuário pediu o fluxo anterior e a tradução dos seis passos; o README do commit599d238 descreve downloads das quatro plataformas. Restauramos esse comportamento com proteção dos originais importados.

AUTH: user said "Volte o app como estava antes dessa refatoração, assim este app nao funciona e nao serve pra nada."

## Alterações planejadas e limites

- Código funcional original restaurado a partir do Git, sem reescrever extratores.
- Não associar aplicativo Meta ao portfólio SoluxMart e não usar tokens/cookies.
- Versão1.0.1/code3 permite instalar sobre1.1.0/code2 sem desinstalar ou limpar dados.
- Mantida a correção Fragment1.8.9 que evita incompatibilidade conhecida com ActivityResult.
- Dados SQLite preservados, mesmo schema/versão1 e sem migração destrutiva.
- Dois caminhos de remoção ignoram exclusão física quando `platform == "LOCAL"`.
  Histórico pode remover a referência; arquivos originais ficam intactos. Grants
  persistidos antigos permanecem, sem adicionar rotina de reconciliação neste retorno.
- Recursos e testes exclusivos da importação/arquivo direto foram retirados do código
  ativo e preservados no snapshot, não adaptados artificialmente ao comportamento antigo.
- Documentos de04/11 sobre a refatoração passam a ser históricos/propostas de integração.
- Lint manteve `abortOnError=true`. A primeira execução encontrou três erros legados
  `WrongConstant`: flags de MediaExtractor não são flags de MediaCodec. Corrigidos
  os três callers com uma função comum, mapeando sync/partial e rejeitando encrypted.
  Não há supressão, baseline de lint nem afrouxamento de assertions.

TWINS: searched info.flags = extractor.sampleFlags - found 2 other sites: Mp4Remuxer.kt:153 e Mp4Remuxer.kt:178; os três callers agora usam sampleBufferFlags.

Snapshot local (ignorado pelo Git):
`app/build/rollback/20261105-090716/refatoracao.zip` e `vera-refatorado-1.1.0.apk`.
ZIP validado antes de restaurar arquivos. Não inclui keystore, local.properties ou .env.

## Verificação

Resultados já observados:

- Quatro testes Python passaram: IDs nas duas telas, inglês fiel, seis traduções
  não vazias em30 idiomas, português com os seis textos originais e sem duplicatas JSON.
- Comparação com HEAD confirmou que todas as entradas anteriores de cada catálogo
  existente continuam idênticas; só foram acrescentadas seis chaves.
- Primeiro APK instalado com `adb install -r`, sem desinstalar/limpar dados. Aplicativo
  iniciou e conservou o registro LOCAL criado pelo QA anterior e o idioma inglês.
- AVD próprio `MediaLink_Authorized_API35`, serial `emulator-5554`: os seis passos em inglês
  foram lidos da árvore nativa de acessibilidade nas duas telas. Capturas em
  `app/build/qa-import/rollback-home.png` e `rollback-how.png`.
- Limpeza nativa do histórico removeu o registro de teste LOCAL; os arquivos
  PNG/WAV/MP4 de QA mantiveram SHA-256 idêntico ao snapshot anterior.
- Rafael revisou flags, proteção de originais, SQLite e versionamento; sem blocker.
  Não houve teste real de remux/partial frames/mídia criptografada.
- `git diff --check` passou. Parsers, Core.kt, Download.kt e manifesto foram
  comparados com o Git e permanecem iguais ao commit original.

- Compilação final `assembleDebug` concluída; seis testes JVM passaram, sem
  falhas/erros: dois de compatibilidade LOCAL e quatro de tradução de flags.
- APK final instalado novamente por cima, versão1.0.1/code3, target35. A tela inicial
  traduzida foi observada novamente no Android; os30 JSON dentro do APK são iguais
  aos arquivos de origem. Nenhuma mudança foi feita no código após esse build.
- SHA-256 do APK final:
  `10145BD3D9DB2E51597CF2B0A10C113314EDD8F945874377F4869A9F986B19A3`.

Lint final passou com zero erros/fatais e 27 avisos; `abortOnError=true`.
Comando final `assembleDebug testDebugUnitTest lintDebug`: BUILD SUCCESSFUL.
APK debug: 18626901bytes em `app/build/outputs/apk/debug/app-debug.apk`.
AVD mantido aberto e visível; após o teste de rede abaixo, ficou na prévia do YouTube. Não houve commit, push, publicação,
nova integração Meta ou teste em aparelho físico nesta etapa.

## Riscos e próxima etapa

Restaurar código anterior não garante que extratores e serviços externos continuem
funcionando hoje. Disponibilidade por rede/plataforma exige teste próprio e não será
inferida de build ou testes locais. Não houve nova autorização de plataforma nem
validação jurídica por este retorno. Próxima etapa: teste manual do usuário no AVD.
Cobertura global não foi medida nem se afirma90%; o código legado restaurado não
possuía essa bateria de testes. Não houve revisão de tradução por falantes nativos.

## Teste adicional de rede e prévia YouTube

Em05/11, usuário reportou UnknownHostException para www.youtube.com. Verificação
no próprio AVD confirmou resposta por IP e resolução/resposta do hostname; não foi
preciso mudar DNS ou reiniciar o emulador. Ao tocar Try again no erro existente, o
mesmo link passou para Preview com metadados, duração2:24 e opções Video1280p/MP4
17.8MB e Audio/M4A2.2MB. Esses tamanhos são rótulos exibidos pelo parser, não bytes
transferidos. AVD deixado nessa prévia para teste do usuário. Nenhum arquivo desse
vídeo foi baixado; sucesso de transferência integral e outras três plataformas
continuam não verificados. A falha de DNS não persistiu durante a verificação.

## Encerramento em05/11/2026

O usuário confirmou: “Tudo funcionando, traduções corretas.” Essa confirmação é
manual do usuário; não substitui os limites dos testes automatizados registrados acima.

AUTH: user said "Tudo funcionando, traduções corretas. Agora delete arquivos desnecessarios no emulador e encerre o emulador, depois apague arquivos desnecessarios no deste projeto, faça o commit e push para o github e vamos encerrar este projeto"

- Removidos17 XML/PNG de captura QA na raiz do armazenamento emulado e cinco mídias
  sintéticas em Download. Nenhum arquivo baixado pelo usuário foi selecionado.
- Confirmado nome do AVD próprio antes da ação. `emu kill` concluiu; lista adb vazia.
  Imagem/configuração do AVD preservada para eventual retomada; outro projeto não foi tocado.
- APK final e relatórios de validação continuam locais e ignorados pelo Git.
- Limpeza recursiva local de caches/QA/backups foi bloqueada pela revisão automática
  (`blocked by policy`), inclusive tentativa restrita aos três diretórios QA/backup
  explicitamente verificados. Não houve exclusão desses diretórios nem contorno do bloqueio.
  Esses resíduos não serão enviados ao GitHub. A limpeza local permanece limitada.
- Documentos da abordagem abandonada estão marcados como históricos, não como
  comportamento atual. Código, testes, documentação, wrapper e screenshots de produto
  são arquivos intencionais; keystore e local.properties permanecem privados/ignorados.
- Commit/push para `origin/main` autorizados. O resultado de sincronização será
  verificado comparando HEAD/remoto e informado no encerramento do chat. Não houve
  autorização ou execução de nova release assinada, publicação em loja ou deploy.

Projeto encerrado funcionalmente. Não há próxima implementação planejada; retomar
somente por nova solicitação. Arquivos temporários locais bloqueados na revisão
automática permanecem como pendência de limpeza, sem afetar o código entregue.
