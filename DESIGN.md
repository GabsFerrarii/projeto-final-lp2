# Design System

## Direction

**Campus Atlas**: uma interface de operação acadêmica com a precisão de uma ficha de reserva e a sensação de um mapa de campus. A base é clara e quente; o verde profundo identifica ação e confiança; azul ardósia organiza dados; amarelo de sinalização marca estados que pedem atenção.

## Tokens

- Ink: `#14231F`
- Deep green: `#0E4F3B`
- Leaf: `#2F8F68`
- Signal: `#E3A93B`
- Canvas: `#F3F5F0`
- Paper: `#FFFFFF`
- Line: `#D7E1D9`
- Muted: `#607168`

Typography uses a system sans for controls and a restrained serif display for page titles. Cards have a 16px radius; controls have a 10px radius; shadows are low and directional. Layout uses a centered 1180px frame with a 12-column grid on wide screens and one column on small screens.

## Interaction

Use motion only for state changes: dialogs, feedback, and list entry. Use transform and opacity, keep transitions short, and respect `prefers-reduced-motion`. Do not animate data that is merely refreshing.

## Components

Shared UI includes `AppLayout`, `AsyncState`, `FeedbackMessage`, `FormField`, `Modal`, `ApiStatus`, and `AdminNavigation`. Tables remain for dense administrative review; user-facing spaces and reservations prefer grouped cards where scanning benefits.
