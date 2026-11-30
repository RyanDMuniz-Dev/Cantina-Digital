# Cantina Digital

**Uma solução Android para gerenciamento de cantinas escolares.**

O Cantina Digital é um aplicativo desenvolvido para auxiliar na administração de cantinas em instituições de ensino, oferecendo uma interface moderna e recursos integrados para organizar as operações do ambiente escolar.

Desenvolvido em Kotlin, utilizando Jetpack Compose e Firebase, o projeto busca oferecer uma base que possa ser adaptada e utilizada por diferentes instituições de ensino.

## Demonstração

<!-- Adicione as capturas de tela em assets/screenshots/ -->

<div align="center">

|                 Tela de Login                  |                   Tela Principal                    |
|:----------------------------------------------:|:---------------------------------------------------:|
| ![Tela de Login](assets/screenshots/login.png) | ![Tela Principal](assets/screenshots/dashboard.png) |

|                  Gerenciamento da Cantina                   |                  Perfil do Usuário                  |
|:-----------------------------------------------------------:|:---------------------------------------------------:|
| ![Gerenciamento da Cantina](assets/screenshots/cantina.png) | ![Perfil do Usuário](assets/screenshots/perfil.png) |

</div>

## Funcionalidades

- **Autenticação:** acesso ao aplicativo utilizando e-mail e senha.
- **Cadastro de usuários:** registro de usuários e informações institucionais.
- **Gerenciamento da cantina:** recursos destinados à organização das operações da cantina escolar.
- **Integração com Firebase:** armazenamento e sincronização de informações na nuvem.
- **Interface moderna:** desenvolvimento baseado no Material Design 3 e Jetpack Compose.
- **Arquitetura organizada:** utilização de injeção de dependências e separação de responsabilidades.

## Tecnologias utilizadas

| Tecnologia              | Finalidade                       |
|:------------------------|:---------------------------------|
| Kotlin                  | Linguagem principal              |
| Jetpack Compose         | Construção da interface          |
| Material Design 3       | Componentes e identidade visual  |
| Firebase Authentication | Autenticação de usuários         |
| Cloud Firestore         | Banco de dados em nuvem          |
| Hilt                    | Injeção de dependências          |
| Kotlin Coroutines       | Processamento assíncrono         |
| KSP                     | Processamento de símbolos Kotlin |
| Vico                    | Visualização de gráficos         |
| Ktor Client             | Comunicação HTTP                 |

## Como executar o projeto

### Pré-requisitos

Antes de começar, certifique-se de possuir:

- [Android Studio](https://developer.android.com/studio) instalado.
- JDK 17.
- Uma conta Google para utilizar o Firebase.
- Um dispositivo Android ou emulador compatível.

### 1. Clone o repositório

Abra um terminal e execute:

```bash
git clone https://github.com/RyanDMuniz-Dev/Cantina-Digital.git
```

Em seguida, abra a pasta do projeto no Android Studio e aguarde a sincronização do Gradle.

### 2. Configure o Firebase

Cada instituição deve possuir o seu próprio projeto Firebase, garantindo a separação dos dados e dos usuários.

1. Acesse o [Firebase Console](https://console.firebase.google.com/).
2. Crie um novo projeto.
3. Selecione a opção para adicionar um aplicativo Android.
4. Registre o aplicativo utilizando o seguinte identificador:

```text
com.example.cantinadigital
```

5. Faça o download do arquivo `google-services.json`.
6. Coloque o arquivo na raiz do módulo `app` do projeto.

A estrutura deverá ficar assim:

```text
Cantina-Digital/
├── app/
│   ├── google-services.json
│   ├── src/
│   └── build.gradle.kts
├── gradle/
├── build.gradle.kts
└── settings.gradle.kts
```

**Importante:** mantenha o nome original do arquivo. Não o renomeie nem o coloque na raiz geral do repositório.

### 3. Ative os serviços do Firebase

Com o projeto Firebase criado, será necessário configurar os serviços utilizados pela aplicação.

**Firebase Authentication**

1. Acesse a seção Authentication no Firebase Console.
2. Entre em Sign-in method.
3. Ative o provedor Email/Password.

**Cloud Firestore**

1. Acesse Firestore Database.
2. Crie um banco de dados.
3. Escolha a localização adequada para a instituição.
4. Configure as regras de segurança conforme os recursos e níveis de acesso da aplicação.

Durante o cadastro, a aplicação utiliza a autenticação do Firebase e registra informações complementares na coleção `users`.

O documento de usuário utiliza os seguintes campos:

| Campo | Descrição |
|:---|:---|
| `uid` | Identificador do usuário no Firebase Authentication |
| `nome` | Nome completo |
| `email` | Endereço de e-mail |
| `turma` | Turma do usuário |

**Atenção à segurança:** não utilize regras que permitam leitura e escrita irrestritas no Firestore. As permissões devem considerar a autenticação, a autorização e as responsabilidades de cada usuário.

### 4. Execute o aplicativo

Após concluir a configuração:

1. Retorne ao Android Studio.
2. Sincronize o projeto com o Gradle.
3. Conecte um dispositivo Android ou inicie um emulador.
4. Execute o aplicativo utilizando a opção Run.

Também é possível gerar uma versão de depuração pelo terminal.

**Windows (PowerShell):**

```powershell
.\gradlew.bat assembleDebug
```

**Linux / macOS:**

```bash
./gradlew assembleDebug
```

O APK de depuração será gerado em:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Implantação em outras instituições de ensino

Uma das possibilidades do Cantina Digital é sua adaptação para diferentes escolas.

A recomendação é utilizar uma instância independente do Firebase para cada instituição.

Isso significa que cada escola terá:

- Seu próprio projeto Firebase.
- Sua própria base de dados.
- Seus próprios usuários e credenciais.
- Suas próprias regras de segurança.

O código-fonte pode ser compartilhado entre as instituições, enquanto cada implantação utiliza a sua própria configuração.

### Personalização

Para adaptar o aplicativo a uma nova instituição, considere:

- Identidade visual e cores institucionais.
- Nome e identificação da escola.
- Informações específicas da instituição.
- Identificador do aplicativo Android, caso seja necessário.
- Configurações e permissões do Firebase.

Caso o identificador do aplicativo seja alterado, também será necessário registrar o novo identificador no Firebase e gerar outro `google-services.json`.

**Observação:** a criação do projeto Firebase e a inclusão do arquivo de configuração são etapas necessárias, mas não substituem a configuração das regras de segurança e dos demais serviços utilizados pela aplicação.

## Estrutura do projeto

O repositório possui a seguinte organização em seu diretório principal:

```text
Cantina-Digital/
├── app/
│   └── src/
├── gradle/
│   └── libs.versions.toml
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── settings.gradle.kts
├── LICENSE.md
└── README.md
```

A pasta `app` contém o módulo principal da aplicação Android, enquanto `gradle` reúne configurações relacionadas às dependências e ao ambiente de compilação.

## Contribuidores

O Cantina Digital é desenvolvido de forma colaborativa.

| Desenvolvedor          | GitHub                                                 |
|:-----------------------|:-------------------------------------------------------|
| Ryan Dias Muniz        | [@RyanDMuniz-Dev](https://github.com/RyanDMuniz-Dev)   |
| Lucas Batista Caldeira | [@Lucas-Batista-C](https://github.com/Lucas-Batista-C) |

Agradecemos a todos que contribuíram para o desenvolvimento e aprimoramento do projeto.

## Licença

Este projeto está licenciado sob a **GNU General Public License v3.0 (GPL-3.0)**.

Isso significa que o software pode ser utilizado, estudado, modificado e redistribuído, desde que sejam respeitadas as condições estabelecidas pela licença, incluindo as obrigações de disponibilização do código-fonte em determinadas formas de distribuição.

Consulte o arquivo [LICENSE.md](LICENSE.md) para acessar o texto integral da licença.

---

<div align="center">

**Cantina Digital**

*Tecnologia e organização para o ambiente escolar.*

Desenvolvido com Kotlin e Jetpack Compose.

</div>