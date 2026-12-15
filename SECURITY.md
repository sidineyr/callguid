# Segurança do CallGuide

## Relatar um problema

Envie uma descrição do problema, da versão afetada e das etapas para reproduzi-lo para **sidiney@edu.univali.br**. Para relatar uma falha, não envie senhas, chaves privadas, documentos de identidade nem dados de crianças. Não publique credenciais em issues, pull requests, logs ou capturas de tela.

## Chaves de assinatura e credenciais

- Keystores privados (`.jks`, `.keystore`, `.p12`, `.pfx`), senhas e backups privados ficam fora do GitHub e dos arquivos distribuídos do aplicativo.
- Guarde a senha separada do backup da chave, preferencialmente em um gerenciador de senhas. O arquivo PKCS12 deve permanecer cifrado.
- A compilação lê a configuração de assinatura por variáveis de ambiente. Não substitua essas referências por valores literais no Gradle, em workflows ou em scripts.
- Se for necessário usar credenciais na integração contínua, use o armazenamento de segredos do GitHub, limite o acesso e confira que nenhum artefato ou log contém a chave ou a senha.
- Certificados públicos e suas impressões digitais podem ser divulgados. Eles não contêm a chave privada. A chave de upload, a assinatura de instalação e a chave pública de licenciamento do Google Play têm funções diferentes.
- O `.gitignore` reduz inclusões acidentais. Ele não remove arquivos já versionados e não impede um envio forçado. Se ocorrer exposição real, revogue ou substitua a credencial afetada; excluir somente o arquivo atual não resolve o histórico.

## Dados e permissões do aplicativo

O candidato Android 2.3 mantém palavras, desenhos e favoritas no aparelho e não cria conta própria nem envia esses exercícios ao desenvolvedor. A variante Play deste lançamento não inclui SDK de publicidade. O AAB inclui Google Play Billing, com a oferta Pro oculta enquanto não houver chave pública válida configurada.

Exportações, quando habilitadas, usam o seletor de documentos do Android e o destino escolhido pelo usuário. Não adicionar acesso amplo ao armazenamento, câmera, microfone, contatos ou localização sem uma necessidade concreta e uma revisão das informações de privacidade.

## Revisão antes de distribuir

- Conferir as permissões e os componentes do binário final, não apenas o manifesto de origem.
- Disponibilizar a Política de Privacidade em uma URL pública ativa, acessível pelo app, coerente com os dados e os SDKs da versão distribuída.
- Revisar as exclusões de backup e de transferência entre aparelhos; `allowBackup=false` sozinho não cobre todos os comportamentos de fabricantes no Android 12 ou superior.
- Manter as declarações de público, anúncios e Segurança dos dados coerentes com o AAB final.
- Antes de ativar compras, testar confirmação, pendência, cancelamento, restauração e reembolso, além de revisar a verificação de compras conforme as recomendações do Google.
- Conferir assinatura, integridade do pacote e ausência de credenciais privadas nos artefatos. A aprovação em um teste ou a existência de uma assinatura não substituem a revisão do Google Play.

## Referências

- [Boas práticas de segurança do Android](https://developer.android.com/privacy-and-security/security-best-practices)
- [Assinatura de apps](https://developer.android.com/studio/publish/app-signing)
- [Regras de backup do Android](https://developer.android.com/identity/data/autobackup)
- [Segurança do Google Play Billing](https://developer.android.com/google/play/billing/security)
- [Política de Dados do Usuário do Google Play](https://support.google.com/googleplay/android-developer/answer/10144311?hl=pt-BR)

Esta política orienta o desenvolvimento e a publicação. Ela não é uma certificação de conformidade nem uma garantia de ausência de vulnerabilidades.
