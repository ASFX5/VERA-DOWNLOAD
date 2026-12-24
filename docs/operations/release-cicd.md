# Releases Android: operação permanente

## Estado

CI produz novos candidatos por commit. Assinatura e publicação automáticas ainda
dependem de custódia isolada das chaves existentes e de permissões Play, configuradas
uma única vez. APK/AAB unsigned dos artifacts não são instaladores publicados.

## Fluxo de desenvolvimento

1. Alterar código e abrir PR para main. CI executa scanner, testes, lint e build Linux.
2. Atualizar `versionName` e `versionCode` em `app/build.gradle.kts` para uma release.
   `versionCode` nunca pode reutilizar código já enviado à Play com outro conteúdo.
3. Após merge, criar tag `vX.Y.Z` exatamente igual ao `versionName` do commit.
4. CI recompila APK e AAB no mesmo build, verifica versões, integridade, ausência de
   assinatura, igualdade dos DEX e registra SHA/run/hashes/tamanhos.
5. Após provisionamento do publicador, somente candidato de tag autorizado poderá
   receber assinatura e publicação. Candidatos de PR/main servem para validação.

Uma alteração gera build novo. Promoção/repetição de publicação usa o artefato
imutável já validado daquela versão; não substitui silenciosamente seus bytes.

## CI implementado

- `.github/workflows/release-candidate.yml`: push main, PR main, tags `v*`, manual.
- VM Linux efêmera dedicada ao job, preflight CPU/RAM/disco/I/O/swap e sem retry OOM.
- Checkout SHA exato, sem persistência de credenciais, permissões `contents: read`.
- Gitleaks integral bloqueante; exceção estreita da configuração pública YouTube
  exige nova prova de igualdade oficial na mesma execução, sem registrar valor.
- JDK17, SDK36, testes JVM/Python, lint, assembleRelease e bundleRelease.
- Verificação APK unsigned/ZIP/zipalign e AAB unsigned/bundletool/metadados/DEX.
- Artifact `media-link-candidate-<SHA>-<attempt>` com validade de7 dias; proveniência e
  checksums em `manifest.json`/`SHA256SUMS.txt`. Relatórios de falha são sanitizados.
- Nenhum keystore ou credencial Play fornecido ao build.

O scanner depende da disponibilidade HTTPS oficial YouTube. Indisponibilidade ou
alteração da configuração bloqueiam a exceção; não se desabilita scanner para liberar.
Tag divergente da versão bloqueia build. Código Play monotônico é gate do publicador,
pois esta etapa deliberadamente não possui acesso Play.

## Configuração inicial pendente

1. Definir host/identidade do assinador e custodiante, fora do poder administrativo
   do agente. Preservar chaves atuais; backup criptografado validado pelo titular
   antes de migração com risco. O agente não lê/copia chaves ou senhas reais.
2. Assinador aceita contrato fixo de candidato verificado (repo/owner imutáveis,
   workflow permitido, tag, SHA, run, digest, package, versões); nunca executa código
   ou Gradle do repositório com acesso às chaves. Rejeita PRs e payloads arbitrários.
3. Inventariar certificados públicos GitHub/upload/Play App Signing. Não trocar
   assinatura/appId ou desinstalar para contornar incompatibilidade no celular.
4. Provisionar OIDC/WIF e identidade Play limitada ao aplicativo/trilhas aprovadas.
   Não usar chave JSON estática. Configurar autorização GitHub mínima de publicação.
5. Publicador verifica assinatura esperada e payload após assinatura, conserva
   proveniência e publica APK+checksums no GitHub; envia AAB à trilha Play autorizada.
6. Publicador inventaria trilhas/códigos existentes, garante idempotência e serializa
   releases; usa `changesInReviewBehavior=ERROR_IF_IN_REVIEW` para preservar revisão.
7. Validar cadeia na trilha interna; habilitar promoção de produção conforme política
   do titular. Google mantém análise e aprovação próprias, sem prazo garantido.

GitHub Secrets/masking isoladamente não impedem acesso de quem pode editar workflows
e administração. O domínio do assinador precisa de barreira real e testes sintéticos.
O runtime Windows atual não tem barreira de credenciais comprovada.

## Validação e limites

Verificadores têm testes sintéticos, sem credenciais reais. Build/lint/testes do app
rodam exclusivamente em Linux. Cobertura global90%, E2E/device e publicação Play não
estão comprovados por esses checks. Avisos de lint existentes não equivalem a erros.
Não publicar candidato como release completa sem assinatura/certificado validados.

Rollback desta mudança de CI: commit corretivo restaura o workflow anterior, sem
reescrever histórico ou alterar versões já publicadas. Publicação não permite
downgrade Android; regressão requer nova versão/code crescente.

Referências: [assinatura Android](https://developer.android.com/studio/publish/app-signing),
[bundletool](https://developer.android.com/tools/bundletool),
[Play commit](https://developers.google.com/android-publisher/api-ref/rest/v3/edits/commit).
