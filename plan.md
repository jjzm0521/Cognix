# Plan Maestro de Ingeniería: **Cognix**

---

## 1. Visión del Producto
Una plataforma de aprendizaje adaptativo universal (polimórfica) que utiliza inyección de dependencias para enseñar desde idiomas hasta ciencias complejas.

*   **Diferenciador Académico:** Arquitectura "Serverless BYOK" (Bring Your Own Key) para sostenibilidad económica.
*   **Diferenciador Pedagógico:** Implementación técnica de la *Hipótesis del Input (i+1)* y el *Algoritmo FSRS v5*.

---

## 2. Arquitectura de Software: "Las 3 Capas"
Para garantizar escalabilidad, el sistema desacopla los datos de su presentación.

### A. Capa de Datos (Data Layer)
Esquema agnóstico. La base de datos no distingue entre "Inglés" y "Metrología", solo guarda estructuras JSON validadas por **Zod**.

#### Schema: `Card` (Contenido)
```typescript
type Card = {
  id: string;
  deckId: string;
  templateId: "simple_qa_v1" | "cloze_v1" | "english_mastery_v2";
  content: Record<string, any>; // El contenido varía según el templateId
  tags: string[];
  createdAt: number;
};
```

#### Schema: `ReviewState` (Progreso)
Separado de la tarjeta para permitir reiniciar mazos sin perder datos.
```typescript
type ReviewState = {
  cardId: string;
  state: 'new' | 'learning' | 'review';
  due: number;          // Timestamp del próximo repaso
  stability: number;    // Días que dura el recuerdo (Variable FSRS)
  difficulty: number;   // 1-10 (Variable FSRS)
  retrievability: number; // % Probabilidad de recordar hoy
};
```

### B. Capa de Evaluación (Review Engine)
Un único flujo lógico para todas las materias.
1.  **Input:** Usuario califica (*Again/Hard/Good/Easy*).
2.  **Motor:** FSRS v5 calcula nuevos parámetros.
3.  **Output:** Actualiza `ReviewState`.

### C. Capa de Renderizado (UI Layer)
Patrón **Strategy**. El componente `CardRenderer` recibe el `templateId` e inyecta el componente visual correspondiente (ver sección *Templates*).

---

## 3. Catálogo de Templates (El "Polimorfismo")

### 1. Simple Flashcard (`simple_qa_v1`)
*   **Uso:** Conceptos rápidos, definiciones cortas.
*   **Estructura:** `{ "front": string, "back": string }`
*   **UI:** Tarjeta volteable estándar.

### 2. Universal Cloze (`cloze_v1`)
*   **Uso:** Metrología, Leyes, Normas ISO, Medicina.
*   **Estructura:** `{ "text": "La unidad del tiempo es el {{c1::segundo}}.", "hint": "Sistema SI" }`
*   **UI:** Renderiza el texto y oculta dinámicamente los bloques `{{c1::...}}`.

### 3. English Mastery (`english_mastery_v2`)
*   **Uso:** Aprendizaje profundo de idiomas (Enfoque Krashen).
*   **Estructura:**
    ```json
    {
      "word": "Ubiquitous",
      "ipa": "/juːˈbɪk.wɪ.təs/",
      "audio": "url...",
      "context_vectors": [
        { 
          "sentence": "Smartphones are {{c1::ubiquitous}} now.", 
          "translation": "..." 
        }
      ]
    }
    ```
*   **UI:** Muestra primero la oración con contexto (Cloze), luego revela definición, IPA y audio.

---

## 4. Estrategia Económica: BYOK (Para la Universidad)
Para demostrar viabilidad sin presupuesto de servidor:
1.  **Modelo:** El estudiante usa su propia API Key de Google Gemini (Free Tier).
2.  **Seguridad:**
    *   La llave se guarda en `sessionStorage` (se borra al cerrar navegador) por defecto.
    *   Opción "Persistir Llave" (encriptada en `localStorage`) solo bajo demanda.
3.  **Ventaja:** Costo cero para el desarrollador. Escalabilidad infinita.

---

## 5. Pedagogía: "Smart Mix" & Modos
Reglas de generación y estudio para evitar frustración.

*   **Regla de Generación (70/25/5):** Al pedirle a la IA que cree un mazo, el prompt del sistema exige: 70% conceptos básicos, 25% aplicación en contexto, 5% excepciones complejas.
*   **Modo Aprender:** Sesión guiada sin penalización. Muestra pistas inmediatamente.
*   **Modo Repaso:** Algoritmo FSRS puro.
*   **Interleaving:** Capacidad de estudiar un mazo mezclado (Inglés + Metrología) para mejorar la neuroplasticidad.

---

## 6. UX/UI: La Ciencia de lo Atractivo
*   **Regla de los 20 Segundos:** Abrir app -> Repasar 1ª tarjeta < 20s.
*   **Feedback Sensorial:** Haptics (vibración) al deslizar tarjetas.
*   **Glassmorphism:** Diseño moderno y limpio.
*   **Métricas Humanas:** Heatmap de actividad (tipo GitHub) en lugar de gráficos complejos.

---

## 7. Ruta de Implementación (Orden Estricto)

### Fase 1: El Core Universal (MVP)
*   [ ] Configurar base de datos con Schemas definidos.
*   [ ] Crear Renderer para `simple_qa` y `cloze` (esto habilita Metrología ya).
*   [ ] Sistema de repaso manual (sin algoritmo complejo aún, solo UI).

### Fase 2: UX que Engancha
*   [ ] Dashboard con Heatmap.
*   [ ] Animaciones de Swipe.
*   [ ] Modo Oscuro.

### Fase 3: BYOK & IA Generator
*   [ ] Panel de Settings para API Key.
*   [ ] Generador: Prompt -> JSON -> Preview -> Save.

### Fase 4: Pipeline de Importación Avanzada
*   [ ] Pegar texto largo -> Extraer conceptos -> Selección humana -> Generar tarjetas.

---

## Prompt Maestro (Configuración IA)

> **Rol:** Eres un generador de tarjetas para una app tipo Anki con FSRS.
> **Tarea:** Genera un mazo de tarjetas en JSON válido usando SOLO los templates permitidos y el esquema indicado.

### Restricciones Críticas:
1. Responde **ÚNICAMENTE** con JSON (sin Markdown, sin explicaciones, sin texto adicional).
2. **No inventes datos:** si falta precisión, escribe contenido general y correcto sin detalles dudosos.
3. Español neutro.
4. Produce exactamente `{N}` tarjetas.

### Templates Permitidos:
*   **A) `simple_qa_v1`**
    *   `content = { "front": string, "back": string, "hint"?: string }`
*   **B) `cloze_v1`**
    *   `content = { "text": string }`
    *   *Regla cloze:* usa `{{c1::...}}`, `{{c2::...}}` etc.
    *   Máximo 2 clozes por tarjeta.
    *   No repitas `c1` y `c2` dentro de la misma tarjeta.

### Esquema de Salida (Obligatorio)
```json
{
  "deck": {
    "name": string,
    "description": string,
    "language": "es",
    "tags": string[]
  },
  "cards": [
    {
      "templateId": "simple_qa_v1" | "cloze_v1",
      "templateVersion": 1,
      "tags": string[],
      "content": { ... }
    }
  ]
}
```

### Criterios de Calidad:
*   **Distribución:** 60% `cloze_v1`, 40% `simple_qa_v1`.
*   **Pedagogía:** Evita definiciones circulares. Respuestas cortas (1–3 frases). Pistas (`hint`) solo si realmente ayuda (máx 6–10 palabras).

---

## 💡 Idea de Interfaz (UI/UX) — “Focus-first, frictionless”

### 🎯 Principio Base
Abrir → repasar en 1 tap → cerrar con sensación de progreso. Nada de menús pesados ni distracciones.

### 🧭 Estructura General

#### 1️⃣ Home / Hoy (Pantalla Principal)
Es LA pantalla clave.
*   **Header Limpio:** "Hoy" (Subtexto: 12 tarjetas · ~8 min).
*   **CTA Central:** Botón grande "▶️ Repasar ahora".
*   **Stats:** 🔥 Racha: 7 días | 📊 Retención: 85%.
*   **Visual:** Heatmap semanal estilo GitHub minimalista.
*   **Estilo:** Fondo claro + tarjetas con glassmorphism suave.

#### 2️⃣ Pantalla de Repaso (El Corazón)
*   **Tarjeta:** Centrada, flotante.
*   **Front:** Texto grande, legible. Botón sutil "Mostrar pista". Progreso: 3 / 10.
*   **Back:** Animación suave (fade + slide). Respuesta clara (resaltado en clozes).
*   **Gestos:**
    *   ⬅️ Again
    *   ⬇️ Hard
    *   ➡️ Good
    *   ⬆️ Easy
*   **Feedback:** Haptic corto + micro-animación sutil.

#### 3️⃣ Pantalla Decks (Organización)
*   Grid o lista limpia con colores identificativos.
*   Muestra: Pendientes hoy, Total de tarjetas, Último estudio.
*   Botón flotante: `+ Crear deck`.

#### 4️⃣ Crear Contenido (IA/Manual)
*   **Opción A – Manual:** Elegir template -> Editor limpio -> Preview en vivo.
*   **Opción B – Con IA:** Campo de prompt -> Selector N tarjetas -> Generar -> Preview -> ✔ Aceptar | 🔄 Regenerar.

#### 5️⃣ Settings
*   API Key (BYOK) | Borrar Key.
*   Modo Oscuro/Claro.
*   Exportar / Importar JSON.

### 🎨 Estilo Visual
*   **Paleta:** Fondo Gris muy claro o Dark Slate. Tarjetas blanco/oscuro translúcido.
*   **Acento:** Un solo color (Azul, Verde o Violeta suave).
*   **Tipografía:** Sans moderna (Inter, SF Pro, Manrope). Mucho espacio en blanco, bordes redondeados.

### 🧠 El "Toque Mágico"
Al terminar: *"Listo por hoy. Tu cerebro te lo va a agradecer mañana."*
Opción opcional de `+5 tarjetas extra` para dar sensación de control.

---
*Convertir esto en un brief de diseño para Figma, listo para prototipar.*