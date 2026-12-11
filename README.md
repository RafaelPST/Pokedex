# Pokédex

App Android feito com Jetpack Compose para o trabalho final da disciplina.

O app lista os Pokémon da primeira geração usando a [PokeAPI](https://pokeapi.co). Dá para buscar por nome ou número, abrir os detalhes de cada um (tipos, altura, peso e atributos) e salvar os favoritos no celular.

## Pré-requisitos

- Android Studio (versão recente)
- Android SDK 36
- Emulador ou celular com Android 8.0 ou superior, conectado à internet

O projeto não usa chave de API nem senha, porque a PokeAPI é aberta. Por isso não tem nenhum arquivo de configuração local para criar.

## Como rodar

1. Clonar o repositório:
   ```
   git clone <url-do-repositorio>
   ```
2. No Android Studio, ir em **File > Open** e abrir a pasta do projeto.
3. Esperar o Gradle sincronizar. Se pedir para instalar o SDK 36, é só aceitar.
4. Escolher um emulador ou celular e clicar em **Run**.

Também dá para compilar pelo terminal com `./gradlew assembleDebug`.

## Telas

- **Lista**: todos os Pokémon com campo de busca
- **Detalhes**: informações do Pokémon e botão de favoritar
- **Favoritos**: Pokémon salvos, com opção de remover

## Tecnologias

- Kotlin e Jetpack Compose (Material 3)
- Navigation 3
- ViewModel, StateFlow e Coroutines
- Retrofit com kotlinx.serialization
- Coil para as imagens
