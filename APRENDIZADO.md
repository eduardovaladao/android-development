# Aprendizado — interface AHP–TOPSIS

## Essenciais para apresentar

| Conceito | Onde ver | O que explicar |
|---|---|---|
| Composable e Material 3 | `ScreenContent.kt`, `HomeScreen.kt` | O composable descreve o conteúdo a partir do estado atual. O tema fornece tipografia e cores aos componentes. |
| Estado e callbacks | `LoginScreen.kt`, `EvaluationScreens.kt` | A tela recebe valores e emite eventos. Em Kotlin, `(Int) -> Unit` tem o papel de uma interface funcional Java como `IntConsumer`. |
| Chaves e pilha | `NavKeys.kt`, `AppNavigation.kt` | Uma chave é um destino tipado. Adicionar uma chave abre a tela e remover o topo volta. Uma `data class` lembra um `record` Java com igualdade por valor e ainda oferece `copy`. |
| Confirmação e validação | `EvaluationScreens.kt` | A tela exibe a RC recebida e habilita o avanço até 0,10. O formulário bloqueia números inválidos e a revisão mostra a matriz digitada. |

## Para estudar depois

- Em `LoginScreen.kt`, `collectAsStateWithLifecycle` observa o fluxo do ViewModel e converte cada emissão em estado legível pelo Compose.
- Em `AppNavigation.kt`, `rememberSaveable` mantém seleções e valores de interface durante a navegação e restauração. **Nova avaliação** limpa o rascunho e volta à lista da categoria.
- Em `EvaluationScreens.kt`, o callback `onProcess` recebe os valores válidos em ordem de produto e critério. Um integrador pode fornecer esse callback e o estado `Loading` ou `Error`. O botão real fica desabilitado no app atual.
- Em `ProductDetailScreen.kt`, a foto é opcional. A tela só renderiza a imagem quando recebe um recurso.
- Em `SettingsScreen.kt` e `AppNavigation.kt`, a escolha visual é estado de sessão da View.

## Avançados

- Compare `ResultadoAHP` no diagrama de classes com o estado recebido pelos composables. A camada responsável deve publicar a RC e o ranking. A View só exibe e valida a possibilidade de avançar.
- Estude os decoradores de entrada do Navigation 3 para estado salvável e escopo de ViewModels. O `LoginViewModel` atual pertence à Activity.
- Em `EvaluationScreens.kt`, as barras D+ e D− compartilham o mesmo máximo para as distâncias visíveis, preservando a proporção entre produtos.
- Em `EvaluationDemo.kt`, os critérios e o ranking são exemplos fixos. A RC de demonstração é escolhida explicitamente. Nenhum dos exemplos é calculado a partir dos dados digitados.

## Roteiro de apresentação

1. Abra o app, toque em **Entrar como visitante**, busque ou cadastre um apelido e confirme com **Continuar**.
2. Mostre **Configurações**, alterne o tema e volte. Abra uma categoria, os detalhes de um produto e volte à lista.
3. Toque em **Iniciar comparação**. Use **Preencher pares de exemplo** e altere um par com o controle deslizante. Carregue a RC inválida e mostre o avanço bloqueado. Carregue a RC válida.
4. Em **Valores dos produtos**, digite um valor inválido e mostre a validação. Preencha os valores de exemplo, abra a matriz e volte para corrigir uma célula.
5. Abra o **ranking de exemplo** e explique o que mostram o coeficiente e as barras. Mostre que exportar está indisponível. Toque em **Nova avaliação** para demonstrar o reinício.
