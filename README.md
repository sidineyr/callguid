# CallGuide 2.3 - preparação para Google Play

Ateliê de caligrafia em português, com palavras animadas e prática offline. **O traço perfeito é o seu traço.** Esta branch prepara um candidato de lançamento; não confirma publicação nem monetização ativa.

- [Plano de lançamento, monetização e posicionamento](docs/LAUNCH_PLAN.md)
- [Textos prontos da loja](docs/STORE_LISTING.md)
- [Minuta da política de privacidade 2.3](docs/PRIVACY.md)
- [Registro de validação e pendências](docs/VALIDATION.md)

**Decisão de lançamento — 3 de dezembro de 2026:** publicar primeiro como aplicativo educativo gratuito, com o nome público **Letra Perfeita**. O titular confirmou o status **não comerciante** no Play Console. A monetização será reavaliada em uma etapa futura: não ativar produtos, preços, anúncios ou a oferta Pro neste lançamento. Antes de qualquer atividade comercial futura, revisar o enquadramento da conta e as exigências aplicáveis do Google.

## Experiência

52 letras maiúsculas/minúsculas, acentos, ç, números, palavras/frases de até 32 caracteres, animação com pausa e três velocidades, modelo, traços numerados, papel digital, cores, espessura, borracha, desfazer e 12 favoritas. A preparação 2.3 acrescenta frases offline por data do aparelho e pontuação !/?, incluindo Joy!. O conteúdo é inspirado na fonte autoral Sidiney Caligrafia Refinada, preservada no histórico do projeto. A espessura demonstrada é uma simulação visual: não mede força do dedo nem corrige a escrita.

## Distribuições

| Variante | Uso | Compras/anúncios |
| --- | --- | --- |
| free | APK offline de distribuição direta | Sem SDK de compras ou anúncios |
| play | Candidato de distribuição pelo Google Play | Billing 9.1.0; sem anúncios; oferta oculta sem chave pública válida |
| sponsored | Experimento publicitário histórico, separado | Não é a variante proposta para este lançamento |

O Pro prepara exportação em PNG/PDF e até 100 favoritas. É uma compra única, proposta a R$ 24,90 no Brasil; o valor real vem do Play. Produto, preço, chave pública e testes de compra ainda precisam ser concluídos na conta do titular. Recibos locais são assinados, conferidos e reconciliados com a loja quando a consulta funciona. Não há servidor próprio de verificação nem revogação imediata de um reembolso offline.

## Compilar

JDK 17 completo, SDK Android 36 e Build Tools 36.0.0. O wrapper usa Gradle 8.11.1 com SHA-256 fixado. No Windows, usar `gradlew.bat` no lugar de `./gradlew`.

```sh
./gradlew testFreeDebugUnitTest testPlayDebugUnitTest lintPlayRelease
./gradlew assembleFreeDebug bundlePlayRelease
```

O APK de debug usa `com.sidineyr.callguide.preview`, para coexistir com o aplicativo oficial. O AAB de release usa `com.sidineyr.callguide`. Sem variáveis de assinatura, o bundle é **não assinado e não serve para envio**.

## Assinatura de envio e monetização futura

A assinatura oficial de upload é necessária mesmo no lançamento gratuito. A configuração de compras abaixo descreve uma etapa futura; manter a oferta Pro oculta nesta primeira publicação.

No ambiente de build, definir `CALLGUIDE_PLAY_PUBLIC_KEY` com a chave pública de licenciamento do app obtida no Play Console. Ela não é uma chave privada nem uma credencial de conta de serviço. Criar/ativar o produto não consumível `callguide_pro_lifetime` na mesma conta e pacote. Sem essa configuração, não anunciar o Pro disponível.

Para assinar no computador do responsável, definir estas variáveis no ambiente: `CALLGUIDE_UPLOAD_STORE` (caminho da chave), `CALLGUIDE_UPLOAD_STORE_PASSWORD`, `CALLGUIDE_UPLOAD_KEY_ALIAS` e `CALLGUIDE_UPLOAD_KEY_PASSWORD`. Não versionar chave ou senhas. A chave oficial anterior não está neste repositório; não gerar uma chave substituta supondo que manterá a atualização do APK existente.

```sh
./gradlew bundlePlayRelease -PreleaseVersionCode=4
```

Depois do primeiro upload de um código, usar um número maior no próximo, inclusive ao ativar a compra: por exemplo, `-PreleaseVersionCode=5`. Conferir Play App Signing e a estratégia de continuidade antes do envio.

O workflow Android permanece manual e retém artefatos por dois dias. Ele gera prévia e bundle não assinado; não publica na loja e não ativa cobrança.

## Privacidade e lançamento

Desenhos e palavras permanecem locais. Sem conta própria e sem telemetria nova. Compras são processadas pelo Google Play; um comprovante fica no armazenamento privado, sem backup automático. Exportações só vão ao destino escolhido pelo usuário, com a política do provedor caso seja um serviço de nuvem.

Política pública atual: https://sidineyr.github.io/callguid/privacy/. Antes de distribuir a versão 2.3, publicar a política correspondente ao pacote e preencher os formulários com base no AAB final. Testes locais não substituem aparelho físico, compras licenciadas, teste fechado e aprovação do Google.

Código sob licença MIT. Suporte: sidiney@edu.univali.br.
