# Capinotas 1.1 — compilar APK na nuvem

Este pacote contém o projeto Android e uma automação do GitHub Actions.
A compilação acontece nos servidores do GitHub; seu celular ou notebook
não precisa instalar Android Studio, JDK ou SDK Android.

## A. Criar o repositório pelo navegador do celular

1. Entre em https://github.com e faça login (ou crie uma conta).
2. Abra https://github.com/new
3. Em **Repository name**, escreva `Capinotas`.
4. Escolha **Public** para usar Actions sem consumir minutos de Actions
   de repositório privado. Se preferir **Private**, confira a franquia
   de minutos da sua conta.
5. NÃO marque "Add a README", ".gitignore" ou licença.
6. Toque em **Create repository**.

## B. Enviar os arquivos deste ZIP

1. Extraia `Capinotas_Nuvem.zip` no celular.
2. Abra o repositório recém-criado no GitHub.
3. Toque em **Add file** > **Upload files**.
4. Abra a pasta extraída `Capinotas_Nuvem` no seletor de arquivos.
5. Selecione e envie TODO o conteúdo dela, incluindo:
   - `app`
   - `.github` (esta pasta é importante: contém a automação)
   - `build.gradle.kts`
   - `settings.gradle.kts`
   - `gradle.properties`
   - arquivos README
6. Se o seletor não mostrar arquivos ocultos, confirme que a pasta `.github`
   também foi enviada. Sem ela, o fluxo automático não aparece.
7. Desça a página e toque em **Commit changes**.

Dica: se o navegador não permitir selecionar pastas, abra a pasta extraída
no gerenciador de arquivos e selecione os arquivos e pastas internos. Não
envie apenas o ZIP dentro do repositório.

## C. Executar a compilação

O workflow inicia automaticamente após o primeiro envio para a branch `main`.
Para iniciar manualmente:

1. Abra a aba **Actions** do repositório.
2. Se o GitHub pedir, toque em **I understand my workflows, go ahead and enable them**.
3. Selecione **Compilar Capinotas APK** na lista à esquerda.
4. Toque em **Run workflow** > confirme em **Run workflow**.
5. Abra a execução mais recente e aguarde todos os passos ficarem verdes.
   Se algum passo ficar vermelho, a compilação falhou; abra o passo vermelho
   e compartilhe uma captura ou copie o erro.

## D. Baixar o APK

1. Na página da execução concluída, desça até **Artifacts**.
2. Toque em `Capinotas-APK`.
3. Será baixado um ZIP de artefato. Extraia esse ZIP.
4. Dentro estará `app-debug.apk`.
5. Abra o APK no Android e confirme a instalação. Se o Android solicitar,
   permita a instalação para o app Arquivos/navegador usado para abrir o APK.

O artefato fica disponível por 7 dias. Se expirar, execute o workflow novamente.

## O que este APK é

É um APK de depuração (debug), adequado para instalar e testar no seu aparelho.
Ainda não é uma versão assinada para publicação na Play Store.

## Configuração usada

- JDK 17
- Gradle 8.9
- Android Gradle Plugin 8.7.3
- Android SDK 35
- minSdk 26 (Android 8.0 ou superior)

## Sobre o estado do aplicativo

O projeto é uma primeira implementação visual baseada na referência enviada:
tela escura com roxo, pesquisa, filtros, cartões coloridos, editor, seleção
de imagens, cores, estilos e configurações. Alguns elementos ainda são
básicos/demonstrativos e o projeto precisa passar pela compilação e por testes
reais no aparelho. Este pacote não contém um APK já compilado.
