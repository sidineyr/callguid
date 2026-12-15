# Validação da preparação Android 2.3

Registro de 30 de novembro de 2026. Base do código: `source/2.1.0`, commit `14a04e8f7b31cbee312d2e54c2cde8d25fd0bd66`. Candidata em `release/play-store-2.3`. Publicação e cobrança na loja ainda não concluídas.

## Atualização de cadastro — 3 de dezembro de 2026

A conta pessoal Letra Perfeita foi criada. O Play Console informou o envio do recibo da taxa de registro. O e-mail público foi verificado e o titular confirmou a declaração de não comerciante. A primeira publicação será educativa e gratuita; monetização e recebimentos ficam para avaliação futura. O acesso a um Android real foi verificado. Os documentos de identidade foram enviados e permanecem em análise pelo Google; o botão Criar app e a verificação do telefone continuam bloqueados. Uma nova chave de upload foi criada com autorização do titular, e o AAB foi assinado e verificado. Configurar Play App Signing e registrar o certificado de upload continuam pendentes até a liberação da conta. Consulte [o registro da assinatura](SIGNING_RELEASE.md).

Os resultados técnicos abaixo são os do registro de 30/11/2026; as atualizações posteriores de metadados e documentação não alteram o binário nem representam uma nova execução dos testes.

## Concluído localmente

| Verificação | Resultado |
| --- | --- |
| Testes da variante free | 19 testes, zero falhas/erros |
| Testes da variante play | 19 testes, zero falhas/erros |
| Total | 38 execuções de testes aprovadas |
| Composição e fluxo | Nomes/acentos, limites, animação, prática, favoritas, frase do dia e Joy! |
| Compra: prova local | Assinatura legítima aceita; dado adulterado, produto/pacote incorreto, pendência e assinatura inválida recusados |
| PNG e arquivos | PNG válido, dimensões, gravação no destino escolhido, cancelamento e proteção de caminho temporário |
| Trajetórias do arquivo original | 112 glifos e 252 traços válidos; razão mediana de espessura 4:1 |
| Pontuação adicional | ! e ? adicionados ao repositório de modelos; composição testada com os dados Android reais |
| Compilação | APK free de debug, AAB play de release e APK dos testes instrumentados gerados |
| Android lint | Zero erros/fatais; 35 avisos de manutenção/estilo/recursos |
| Integridade | Arquivos APK/AAB abertos e verificados como ZIP sem corrupção |
| Assinatura da prévia | APK verificado por apksigner, esquema v2, um assinante de debug |
| Assinatura da loja | AAB confirmado como não assinado; exige assinatura de upload antes de envio |

Os testes foram executados com JDK 17 completo, SDK 36 e Robolectric SDK 35. O teste de PNG verifica o arquivo e seu fluxo local; não constitui ensaio visual em hardware. A geração nativa de PDF é coberta por `PdfExportInstrumentedTest`, compilado para rodar em Android. Não foi executado aqui porque não houve emulador/aparelho conectado; o Robolectric fixado no projeto não implementa o PdfDocument usado pelo Android.

Os 35 avisos de lint incluem recursos não utilizados, sugestões KTX, strings no código, desenho redundante de fundo, ícone monocromático e componentes históricos. Não equivalem a uma aprovação de acessibilidade, da política de famílias ou do Google Play. A revisão física permanece necessária.

## Artefatos e permissões

- Prévia: pacote `com.sidineyr.callguide.preview`, versão `2.3.0-preview`, código 4, Android 7+ e target 36. Pode coexistir com o pacote oficial; nas configurações do Android, a versão identifica a prévia. Não tem permissão de internet, SDK de compras ou anúncios. A permissão interna de receptor dinâmico vem do AndroidX.
- Loja: pacote `com.sidineyr.callguide`, versão `2.3.0`, código 4, target 36. Manifesto inclui Billing, internet e estado de rede, além da permissão interna do AndroidX. Não inclui AD_ID nem permissões amplas de armazenamento, câmera ou microfone.
- O build entregue está sem chave pública de licenciamento; a oferta Pro permanece oculta. Nenhum preço ou produto foi criado na loja por esta compilação. Os testes usam provas sintéticas assinadas, sem pagamentos reais.

## Pendente antes de publicar ou cobrar

| Dependência | Próxima verificação |
| --- | --- |
| Cadastro | Conta criada, termos aceitos e Android verificado; aguardar análise da identidade pelo Google e liberação da verificação do telefone |
| Assinatura de envio | AAB assinado com nova chave de upload e integridade verificada; configurar Play App Signing, registrar o certificado e decidir a continuidade do APK antigo antes do envio |
| Produto Pro (fase futura) | Não ativar neste lançamento gratuito. Reavaliar enquadramento, produto, preço, chave pública e testes antes de cobrar |
| Recebimentos (fase futura) | Não configurar neste lançamento gratuito; reavaliar quando houver decisão de monetizar |
| Compra licenciada | Testar aprovação, cancelamento, recusa, pendência, confirmação, restauração e reembolso pela faixa Play |
| PDF no Android | Executar o teste instrumentado e abrir/imprimir o PDF em aparelho real |
| Interface | Celular pequeno, tablet, rotação, caneta/dedo, retomada, fonte ampliada e TalkBack |
| Loja | Capturas reais, política pública 2.3, classificação, público-alvo, anúncios e Segurança dos dados do AAB final |
| Teste fechado | Para conta pessoal nova: ao menos 12 testadores inscritos por 14 dias consecutivos; registrar feedback e correções |
| Produção | Pedir acesso e aguardar análise do Google; não há aprovação ou data garantida |

Um teste automatizado de recibos não valida o funcionamento real da conta de pagamentos. O relatório registra a preparação técnica, separada das ações ainda dependentes da Play Console e de dispositivos.
