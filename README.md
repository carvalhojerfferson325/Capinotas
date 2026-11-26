# Capinotas — edição visual 1.1

Projeto Android em Kotlin + Jetpack Compose, atualizado usando a imagem de referência enviada.

## Importar no MobileStudio
1. Extraia o ZIP.
2. Abra MobileStudio > Open Project.
3. Selecione a pasta `Capinotas` que contém `settings.gradle.kts`.
4. Aguarde a sincronização do Gradle.
5. Compile com Build > assembleDebug.

## Requisitos do projeto
- JDK 17
- Gradle 8.9
- Android Gradle Plugin 8.7.3
- Android SDK 35
- Min SDK 26

## O que esta edição aproxima da referência
- Interface escura com roxo como cor de destaque
- Cabeçalho CapiNotas, busca e filtros Todas/Favoritas/Com imagem
- Cartões coloridos com data e miniatura de imagem
- Editor com seleção de imagem, paleta de cores e estilos
- Tela de configurações e navegação inferior

## Transparência sobre o estágio
Esta é uma implementação inicial baseada na referência, não uma cópia pixel a pixel. O desenho da capivara do ícone ainda usa emoji como marcador; a seleção de estilo é visual e ainda não aplica padrões decorativos completos nos cartões; controles de formatação são apenas elementos visuais; algumas opções de configuração são demonstrativas. O APK ainda precisa ser compilado e testado no MobileStudio.
