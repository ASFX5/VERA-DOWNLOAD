# Importação de arquivos e atalhos oficiais

> Documento da etapa anterior: a refatoração de downloads foi revertida por pedido do usuário. Estado atual em [retorno ao fluxo original](../handoff/retorno-fluxo-original.md). Integrações Meta continuam propostas, não implementadas.

## Objetivo e decisão
Etapa autorizada em04/11/2026: importar mídias obtidas oficialmente, oferecer atalhos e
avaliar integrações autenticadas. Não reativar os extratores antigos ou criar login demo.
O estado anterior do README admite apenas arquivos HTTPS diretos; esta etapa acrescenta
referências locais escolhidas pelo usuário, preservando o bloqueio no transporte remoto.

INTENT: o app só aceita links HTTPS diretos; o usuário autorizou importação e atalhos oficiais; o README atual descreve apenas downloads diretos e será atualizado para referências locais sem apagar originais.

## Comportamento
- Seletor Android OpenDocument para um vídeo, áudio ou imagem, somente content URI.
- Reutilizar allowlist MIME atual; confirmar leitura, rejeitar vazios/formatos não suportados.
- Persistir somente read grant; salvar referência DONE em uma única inserção SQLite.
- Sem cópia, upload, download oculto, permissão ampla de armazenamento ou schema novo.
- Evitar duplicata por URI; reimportação pode renovar acesso perdido.
- Marcação explícita LOCAL diferencia originais de arquivos baixados pelo Media Link.
- Excluir/limpar importados remove só histórico e libera read grant se não houver outra
  referência. Nunca chamar delete no provider original importado.
- Erros de provider/permissão são localizados, sem gravar importação incompleta.
- Atalhos constantes HTTPS: TikTok, YouTube Studio, Google Takeout, Instagram e Facebook;
  abertura por ação explícita no aplicativo/navegador externo, sem WebView ou scraping.

## Plano e aceitação
1. [x] Investigar Android SAF e APIs oficiais com Davi/Rafael/Maya.
2. [x] LocalImports, histórico e ViewModel: importação, deduplicação, persistência e remoção segura.
3. [x] Home/ajuda/histórico/configurações: seletor, atalhos e privacidade, design existente.
4. [x] Traduções nos30 idiomas e regressões unitárias de MIME/permissões/remoção.
5. [x] Build, lint bloqueante, testes/cobertura e smoke de importação/restart/exclusão no AVD próprio.
6. [x] Atualizar README, análise de riscos e handoff com evidências e limites reais.

## Validação e limites
Testar MIME inválido, arquivo vazio, provider sem read grant, falha de DB e preservação
de permissões anteriores. Verificar duplicata, seleção cancelada, restart e exclusão
individual/lote sem apagar original. Nova dependência apenas de testes pode ser necessária
para simular ContentResolver/Uri finais, sem dependência nova no APK.

Importação não comprova licença. Arquivos movidos/removidos ou providers indisponíveis
podem invalidar referências persistidas. Provedor escolhido pode buscar conteúdo na
nuvem conforme regras próprias. Integrações OAuth permanecem condicionadas à matriz em
[integrações oficiais](integracoes-oficiais.md); nenhum cadastro ou publicação externa foi autorizado.
