# Amethyst — migração para a base Mojo

## Estado deste pacote

Este diretório usa o projeto MojoLauncher como **base técnica de trabalho**. O código original do Amethyst foi preservado em `migration-reference/amethyst-original-app/` para consulta durante a migração da interface.

**Importante:** este pacote é uma base de migração, não uma integração concluída. A interface do Amethyst ainda não foi transplantada para as classes/telas do Mojo, e nenhum APK foi compilado ou testado.

## Estrutura

- `app_mojo/`: aplicativo e motor do Mojo (base técnica).
- `glfw/`, `sdl/`, `mojoexec/`: módulos nativos usados pelo Mojo.
- `forge_installer/`, `NoBlocklist/`: módulos auxiliares do Mojo.
- `migration-reference/amethyst-original-app/`: recursos Android, telas Java, manifesto e configuração Gradle originais do Amethyst, preservados como referência. Esta pasta não participa da compilação.

## Plano de integração

1. Mapear telas e fluxos do Amethyst para as Activities/Fragments do Mojo.
2. Migrar tema, layouts, drawables, fontes, ícones e strings do Amethyst com resolução explícita de colisões de recursos.
3. Adaptar os controladores visuais para as APIs e modelos do Mojo, sem duplicar Activities nem manter dois motores de inicialização.
4. Unificar autenticação e seleção de perfil sem contornar a verificação de propriedade do Minecraft.
5. Revisar manifesto, permissões, authorities, `applicationId`, namespaces, flavors e assinaturas.
6. Compilar em ambiente com Android SDK/NDK e dependências disponíveis; testar instalação, inicialização, Java, versões e loaders.

## Diferenças técnicas já identificadas

- Amethyst: módulo principal `app_pojavlauncher`, namespace `net.kdt.pojavlaunch`, Gradle Android Plugin 9.3.1, compileSdk 37 e NDK 27.3.13750724.
- Mojo: módulo principal `app_mojo`, namespace `git.artdeell.mojo`, Gradle Android Plugin 8.11.1, compileSdk 36 e NDK 29.0.14206865.
- Os projetos têm estruturas nativas diferentes. O Amethyst possui `jre_lwjgl3glfw`, `arc_dns_injector`, `MioLibPatcher` e `androidnsbypass`; o Mojo possui `glfw`, `sdl`, `mojoexec` e `NoBlocklist`.
- Os recursos Android têm nomes coincidentes e também recursos exclusivos. Copiar a pasta `res` inteira diretamente causaria colisões e não preservaria automaticamente a interface.

## Requisitos para concluir

- Android SDK, NDK e CMake compatíveis com a configuração Mojo.
- Gradle/dependências Maven acessíveis.
- Compilação e testes em dispositivo Android real.

## Licenças

Os dois projetos fornecidos incluem `LICENSE` (LGPL-3.0). Os avisos originais foram mantidos. Verifique também os avisos/licenças de cada dependência e componente nativo antes de publicar o fork.
