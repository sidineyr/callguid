# Assinatura de envio — CallGuide 2.3.0

Registro de 3 de dezembro de 2026. O titular autorizou criar uma nova chave de upload para a primeira publicação no Google Play. O primeiro lançamento permanece educativo e gratuito, sem ativação do Pro ou de anúncios.

## Artefato assinado

| Campo | Valor |
| --- | --- |
| Arquivo | CallGuide_2.3.0_Play_Assinado.aab |
| Pacote | com.sidineyr.callguide |
| Variante | play |
| Versão / código | 2.3.0 / 4 |
| Tamanho | 9.456.636 bytes |
| SHA-256 do AAB | 8a803693a4ebddbe96e32c617ce5830dd3786120b93ebdcacde864be75f90e02 |
| SHA-256 do AAB original | b31bec53daccc10d61f22e26f35ca3cee1534bce34d1841fb5d4eb441384d4ad |
| Commit usado no build original | a80117c31d30081d8df4cd577cffb1649116463a |
| Papel da chave | Upload para a primeira submissão; ainda não registrada no Play Console |
| Algoritmo | RSA de 3.072 bits; SHA256withRSA; resumos SHA-256 |
| Certificado de upload SHA-256 | 2D:00:EF:63:01:D9:EA:F2:11:57:80:B4:E2:E1:A1:83:7A:7A:69:27:CD:E3:DA:45:D2:86:A0:73:C6:5B:A0:01 |

O processo apenas acrescentou a assinatura JAR ao bundle validado. A verificação estrita com jarsigner e o keystore correspondente retornou **jar verified**, com código de saída zero. Os conteúdos das entradas originais do aplicativo foram comparados por SHA-256 e permaneceram iguais; a integridade ZIP também foi conferida. Os testes unitários registrados anteriormente não foram executados novamente nesta etapa de assinatura.

A chave privada e suas credenciais permanecem em um backup privado do titular, fora do repositório. O certificado e sua impressão digital são informações públicas. A chave de upload é diferente da chave pública de licenciamento usada pelo Google Play Billing.

## Estado do envio

A conta Letra Perfeita foi criada e declarada pelo titular como não comerciante. O acesso a Android real foi confirmado. A identidade está em análise pelo Google, e a verificação do telefone e o botão Criar app ainda dependem dessa liberação.

O bundle não foi enviado ao Google Play. Ainda é necessário configurar Play App Signing e o certificado de upload, revisar a continuidade de atualização sobre APKs antigos, publicar a política compatível, preparar capturas reais, preencher os formulários e concluir os testes. A assinatura de upload não estabelece a assinatura que será usada nas instalações.

O AAB não é instalável diretamente. A compilação inclui o SDK de Billing da variante play, com a oferta Pro oculta porque a chave pública de licenciamento não foi configurada. Não há compra ou cobrança ativa nesta preparação.

Se o código 4 já tiver sido enviado quando a conta for liberada, a próxima compilação precisará usar um código maior.

## Referência técnica

[Android Developers — Sign your app](https://developer.android.com/studio/publish/app-signing).
