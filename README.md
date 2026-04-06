# Cognix 🧠

**Cognix** es una plataforma de aprendizaje adaptativo universal (polimórfica) diseñada para optimizar la retención de conocimientos mediante la ciencia cognitiva y la inteligencia artificial.

## 🚀 Visión del Producto
Una herramienta que enseña desde idiomas hasta ciencias complejas utilizando algoritmos de repetición espaciada (FSRS v5) e inyección dinámica de contenido.

### Diferenciadores Clave:
- **Arquitectura "Serverless BYOK" (Bring Your Own Key):** Utiliza tu propia API Key de Google Gemini para una escalabilidad infinita y costo cero para el desarrollador.
- **Enfoque Pedagógico:** Implementación técnica de la *Hipótesis del Input (i+1)* de Krashen y el algoritmo *FSRS v5*.

## 🏗️ Arquitectura: "Las 3 Capas"
El sistema está diseñado para ser agnóstico al contenido, desacoplando los datos de su presentación.

1.  **Capa de Datos (Data Layer):** Esquema flexible basado en JSON y validado por Zod.
2.  **Motor de Evaluación (Review Engine):** Flujo lógico único basado en FSRS v5 para calcular intervalos de repaso.
3.  **Capa de Renderizado (UI Layer):** Patrón Strategy para inyectar componentes visuales según el tipo de contenido (Flashcards, Cloze, English Mastery).

## 🎨 Características de UX/UI
- **Focus-first:** Diseñado para abrir, repasar y cerrar en segundos.
- **Glassmorphism:** Interfaz moderna, limpia y minimalista.
- **Gestos Intuitivos:** Swipe para calificar la dificultad del repaso.
- **Métricas Humanas:** Heatmap de actividad al estilo GitHub.

## 🛠️ Tecnologías
- **Core:** Kotlin / Android (Jetpack Compose preferido).
- **IA:** Google Gemini (vía Vertex AI o Google AI SDK).
- **Algoritmo:** FSRS v5 (Free Spaced Repetition Scheduler).

## 📝 Licencia
Este proyecto es de uso académico/personal. Revisa los términos antes de su distribución.
