# Publicação do servidor

Roteiro para deixar o servidor acessível ao jogo no celular. É um exemplo acadêmico: não há alta disponibilidade, backup nem proteção contra abuso. Leia os [avisos](#avisos) antes de expor o servidor.

## Configuração

Tudo por variável de ambiente; nenhuma credencial fica no código ou no repositório.

| Variável | Padrão | Para quê |
| --- | --- | --- |
| `MISSAOMARTE_ENDERECO` | `127.0.0.1` | Interface de rede. `127.0.0.1` só aceita a própria máquina; `0.0.0.0` aceita a rede |
| `MISSAOMARTE_PORTA` | — | Porta. Se não for definida, vale `PORT` |
| `PORT` | `8080` | Porta informada pelos provedores de nuvem |
| `MISSAOMARTE_DADOS` | `./dados` | Pasta do banco H2. Caminho absoluto ou começando com `./` (a H2 recusa `dados` sem o `./`) |
| `SPRINGDOC_SWAGGERUI_ENABLED` | `true` | `false` desliga a página do Swagger |
| `SPRINGDOC_APIDOCS_ENABLED` | `true` | `false` desliga a descrição OpenAPI (`/v3/api-docs`) |

O Spring converte o nome da propriedade em variável tirando pontos e hífens: `springdoc.swagger-ui.enabled` vira `SPRINGDOC_SWAGGERUI_ENABLED`.

**Verificação de saúde:** `GET /api/saude` responde `200 {"status":"ok"}`, sem token e sem consultar o banco. É a rota que o "Testar conexão" do jogo e os provedores de nuvem usam.

Para gerar o JAR (nome fixo, `build/libs/missao-marte-servidor.jar`):

```powershell
.\gradlew.bat bootJar
```

## Caminho A: Wi-Fi local (celular e computador na mesma rede)

1. **Descubra o IP do computador:**

   ```powershell
   ipconfig
   ```

   Use o "Endereço IPv4" do adaptador Wi-Fi (algo como `192.168.0.15`).

2. **Suba o servidor escutando na rede:**

   ```powershell
   $env:MISSAOMARTE_ENDERECO = "0.0.0.0"; .\gradlew.bat bootRun --console=plain
   ```

   Sem isso, o servidor só atende `127.0.0.1` e o celular não chega nele, mesmo com o firewall liberado.

3. **Libere a porta só para redes privadas.** Em um PowerShell **como administrador**:

   ```powershell
   New-NetFirewallRule -DisplayName "Missao Marte 8080" -Direction Inbound -Protocol TCP -LocalPort 8080 -Action Allow -Profile Private
   ```

   Confira se a rede Wi-Fi está como **Privada** no Windows (Configurações → Rede e Internet). Para remover a regra depois:

   ```powershell
   Remove-NetFirewallRule -DisplayName "Missao Marte 8080"
   ```

4. **Teste pelo navegador do celular:** `http://<IP do computador>:8080/api/saude` deve mostrar `{"status":"ok"}`.
5. **No jogo:** menu → botão **Servidor** → endereço `<IP do computador>`, porta `8080`, sem HTTPS → **Testar conexão** → **Salvar**.

**Alternativas sem rede:**

| Situação | Endereço no jogo | Observação |
| --- | --- | --- |
| Emulador do Android Studio | `10.0.2.2`, porta `8080` | no emulador, `10.0.2.2` é o computador; o servidor pode ficar em `127.0.0.1` |
| Celular no cabo USB (com dados) | `localhost`, porta `8080` | antes, rode `adb reverse tcp:8080 tcp:8080`: o celular passa a enxergar a porta do computador pelo cabo |

## Caminho B: contêiner na nuvem

1. **Construa e teste a imagem localmente** (precisa do Docker Desktop aberto):

   ```powershell
   docker build -t missao-marte-servidor .
   ```
   ```powershell
   docker run --rm -p 8080:8080 -v missao-marte-dados:/dados missao-marte-servidor
   ```

   O `Dockerfile` compila numa etapa com JDK e roda noutra só com JRE, com um usuário sem privilégios, `MISSAOMARTE_ENDERECO=0.0.0.0` e o banco em `/dados`, que deve ser um **volume**.

2. **Publique num provedor que rode contêineres** (Render, Railway, Fly.io, Google Cloud Run e similares). Em geral:
   - aponte o provedor para a pasta `servidor/` do repositório (ele usa o `Dockerfile`) ou envie a imagem para um registro;
   - a porta vem na variável `PORT` (o servidor já lê);
   - configure a verificação de saúde no caminho `/api/saude`;
   - se o plano oferecer **disco persistente**, monte-o em `/dados`;
   - desligue o Swagger com `SPRINGDOC_SWAGGERUI_ENABLED=false` e `SPRINGDOC_APIDOCS_ENABLED=false`.
3. **HTTPS:** o provedor entrega o endereço com certificado (`https://seu-servico.exemplo.com`). No jogo: endereço sem `https://`, porta `443`, **HTTPS ligado**. O APK de release só aceita HTTPS.

## Avisos

- **HTTP só em rede de confiança.** Sem HTTPS, senha e token passam em texto claro e qualquer um na mesma rede pode lê-los. O jogo mostra um aviso quando o endereço usa HTTP fora da rede local.
- **Dados podem sumir.** Planos gratuitos costumam ter sistema de arquivos efêmero: a cada reinício ou nova versão, o banco H2 (contas, partidas, ranking) volta vazio. Use um volume ou disco persistente, ou aceite o ranking como temporário.
- **Partida a frio.** Serviços gratuitos dormem sem uso; o primeiro acesso pode levar dezenas de segundos e passar do tempo limite do jogo (5 s). Abra `/api/saude` no navegador antes de jogar, ou use "Tentar de novo".
- **Segredo do token.** Este servidor não tem segredo de assinatura: os tokens são aleatórios e ficam no banco (só o hash). O que precisa de proteção é o **banco**: quem o copiar tem os hashes das senhas. Não o coloque em pasta pública nem no repositório.
- **Swagger** fica ligado por padrão (útil na demonstração). Num servidor exposto, desligue-o com as variáveis acima.
- **Sem limite de tentativas de login.** Um robô pode testar senhas sem parar; a única defesa é o custo do BCrypt.
- **Nenhuma credencial real** aparece neste roteiro nem no repositório. Não crie variáveis com senhas reais em arquivos versionados.
