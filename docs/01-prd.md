# Vera Downloader — escopo final

Estado em05/11/2026: versão1.0.1/code3, fluxo original restaurado e seis passos traduzidos.
O usuário confirmou funcionamento e traduções e solicitou encerramento do projeto.

## Objetivo e escopo

Receber ou colar links de TikTok, YouTube, Instagram e Facebook, analisar formatos
com os parsers originais e salvar mídia com a fila e o histórico existentes.
Manter interface original, overlay e conversões; nenhuma nova integração Meta ou
associação ao portfólio SoluxMart foi implementada.

## Correções desta entrega

- Seis chaves estáveis para passos Home/Como baixar, com traduções nos30 idiomas.
- Proteção de originais referenciados por registros LOCAL criados na versão1.1.0:
  excluir histórico não exclui esses arquivos. Sem migração destrutiva do SQLite.
- Compatibilidade Fragment1.8.9 e instalação com versionCode crescente.
- Mapeamento correto de flags MediaExtractor/MediaCodec nos três callers de remux;
  amostras criptografadas rejeitadas, sem converter sua flag em configuração de codec.
- Lint bloqueante, dois testes de registros, quatro de flags e quatro de catálogos.

## Aceitação observada

Build e testes passaram; lint sem erros e com27 avisos. Os seis passos foram
observados em inglês nas duas telas do emulador. Atualização preservou histórico e
idioma; limpeza de referência LOCAL preservou arquivos sintéticos byte a byte.
Usuário confirmou o funcionamento manualmente. Cobertura global não foi medida;
Android16/aparelho físico e todos os formatos/conversões não foram homologados.

## Limites

Extratores dependem dos serviços externos e podem falhar; a restauração não cria
licença sobre conteúdo nem aprovação das plataformas. Revisão jurídica e publicação
em loja não integram esta entrega. Artefato final local é debug; release assinada
não foi criada. Sem novas funcionalidades planejadas.

Registro detalhado, evidências e limites de limpeza: [handoff](handoff/retorno-fluxo-original.md).
Documentos anteriores em specs/operations e outros handoffs são históricos.
