package com.koma.camera.data

import com.koma.camera.domain.model.CompositionPreset
import com.koma.camera.domain.model.GuidePrimitive
import com.koma.camera.domain.model.LevelHint
import com.koma.camera.domain.model.NormalizedPoint
import com.koma.camera.domain.model.PresetCategory
import com.koma.camera.domain.model.PresetTip

object PresetCatalog {

    val allPresets: List<CompositionPreset> = listOf(
        // 1. Comida y Café (10 presets)
        CompositionPreset(
            id = "food_1_point",
            name = "1 punto",
            category = PresetCategory.FOOD_CAFE,
            primitives = listOf(
                GuidePrimitive.Circle(0.667f, 0.333f, 0.16f),
                GuidePrimitive.PointAnchor(0.667f, 0.333f)
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Punto focal en tercio superior",
                recommendedZoom = "1x 50MP o 2x",
                lightingTip = "Ubica una ventana al costado o detrás en diagonal para resaltar texturas y brillo en bebidas o postres sin sombras duras.",
                angleHint = "Ángulo 45° o tres cuartos manteniendo el horizonte nivelado (0°).",
                steps = listOf(
                    "Coloca el plato o taza principal exactamente dentro del círculo en la intersección superior derecha.",
                    "Deja los dos tercios restantes con mesa limpia, servilleta o desenfoque natural del lente 2x.",
                    "Toca el círculo para enfocar y baja ligeramente la exposición (-0.3 EV) si el plato es blanco."
                )
            )
        ),
        CompositionPreset(
            id = "food_2_point",
            name = "2 puntos",
            category = PresetCategory.FOOD_CAFE,
            primitives = listOf(
                GuidePrimitive.Circle(0.333f, 0.28f, 0.18f),
                GuidePrimitive.Circle(0.667f, 0.68f, 0.18f)
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Diálogo diagonal de 2 elementos",
                recommendedZoom = "1x 50MP o 2x",
                lightingTip = "Luz lateral suave (45° desde ventana) para dar volumen a ambos recipientes y evitar reflejos directos del techo.",
                angleHint = "Ángulo 35°–45° con nivel de horizonte activo en 0°.",
                steps = listOf(
                    "Sitúa la bebida o acompañamiento secundario en el círculo superior izquierdo.",
                    "Encuadra el plato protagonista en el círculo inferior derecho para crear lectura visual en diagonal.",
                    "Con el zoom 2x del Galaxy A56 comprime la distancia entre ambos elementos sin distorsionar bordes."
                )
            )
        ),
        CompositionPreset(
            id = "food_triangle_1",
            name = "Triángulo 1",
            category = PresetCategory.FOOD_CAFE,
            primitives = listOf(
                GuidePrimitive.Circle(0.24f, 0.63f, 0.085f),
                GuidePrimitive.Circle(0.39f, 0.72f, 0.085f),
                GuidePrimitive.Circle(0.69f, 0.32f, 0.085f),
                GuidePrimitive.Polyline(
                    points = listOf(
                        NormalizedPoint(0.24f, 0.63f),
                        NormalizedPoint(0.39f, 0.72f),
                        NormalizedPoint(0.69f, 0.32f)
                    ),
                    closed = true
                )
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Triángulo asimétrico clásico de café",
                recommendedZoom = "1x 50MP",
                lightingTip = "Aprovecha luz natural de costado para dibujar textura en la espuma del café y migas del plato.",
                angleHint = "Inclinación de 45° sentado frente a la mesa con horizonte recto.",
                steps = listOf(
                    "Alinea dos elementos cercanos en los círculos inferiores (taza, vaso o cubierto).",
                    "Ubica el plato o botella más alta en el vértice superior derecho para equilibrar la escena.",
                    "Usa 1x (50 MP OIS) para máxima nitidez en el primer plano manteniendo un fondo suave."
                )
            )
        ),
        CompositionPreset(
            id = "food_triangle_2",
            name = "Triángulo 2",
            category = PresetCategory.FOOD_CAFE,
            primitives = listOf(
                GuidePrimitive.Circle(0.25f, 0.35f, 0.09f),
                GuidePrimitive.Circle(0.74f, 0.42f, 0.11f),
                GuidePrimitive.Circle(0.44f, 0.72f, 0.13f),
                GuidePrimitive.Polyline(
                    points = listOf(
                        NormalizedPoint(0.25f, 0.35f),
                        NormalizedPoint(0.74f, 0.42f),
                        NormalizedPoint(0.44f, 0.72f)
                    ),
                    closed = true
                )
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Triángulo invertido de mesa amplia",
                recommendedZoom = "1x 50MP o 0.5x",
                lightingTip = "Evita el flash integrado; si el café es cálido de noche, activa el modo Noche o busca luz de lámpara lateral.",
                angleHint = "Ángulo medio (40°–55°) con horizonte nivelado.",
                steps = listOf(
                    "Coloca el plato principal en el círculo inferior amplio más cerca de la cámara.",
                    "Distribuye bebida y acompañamiento en los dos círculos superiores derecho e izquierdo.",
                    "Usa 0.5x solo si la mesa es muy grande y quieres capturar más ambiente sin alejarte."
                )
            )
        ),
        CompositionPreset(
            id = "food_top_tri",
            name = "Cenital Tri",
            category = PresetCategory.FOOD_CAFE,
            primitives = listOf(
                GuidePrimitive.Circle(0.50f, 0.26f, 0.11f),
                GuidePrimitive.Circle(0.26f, 0.68f, 0.11f),
                GuidePrimitive.Circle(0.74f, 0.68f, 0.11f),
                GuidePrimitive.Polyline(
                    points = listOf(
                        NormalizedPoint(0.50f, 0.26f),
                        NormalizedPoint(0.26f, 0.68f),
                        NormalizedPoint(0.74f, 0.68f)
                    ),
                    closed = true
                )
            ),
            levelHint = LevelHint.FLATLAY_90,
            tip = PresetTip(
                title = "Triángulo equilátero cenital",
                recommendedZoom = "1x 50MP o 2x",
                lightingTip = "Vigila que tu propia sombra y la del teléfono no caigan sobre los platos; gira la mesa o acércate a una ventana lateral.",
                angleHint = "Cenital estricto a 90°: espera a que la diana central se ponga verde salvia.",
                steps = listOf(
                    "Inclina el Galaxy A56 paralelo a la mesa hasta activar la diana cenital.",
                    "Centra tres platos o tazas equivalentes en los tres vértices del triángulo.",
                    "Dispara con el botón físico de volumen para evitar micro-movimientos al pulsar la pantalla."
                )
            )
        ),
        CompositionPreset(
            id = "food_l_line",
            name = "Línea L",
            category = PresetCategory.FOOD_CAFE,
            primitives = listOf(
                GuidePrimitive.Oval(0.33f, 0.65f, 0.26f, 0.14f),
                GuidePrimitive.Oval(0.69f, 0.38f, 0.12f, 0.27f),
                GuidePrimitive.Polyline(
                    points = listOf(
                        NormalizedPoint(0.07f, 0.65f),
                        NormalizedPoint(0.69f, 0.65f),
                        NormalizedPoint(0.69f, 0.11f)
                    ),
                    closed = false
                )
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Composición en L (plato + bebida alta)",
                recommendedZoom = "1x 50MP o 2x",
                lightingTip = "Contraluz suave o luz lateral resalta la silueta vertical de copas, botellas o cafés fríos.",
                angleHint = "Ángulo bajo-medio (25°–40°) con horizonte alineado.",
                steps = listOf(
                    "Encuadra un plato alargado, tabla o bandeja dentro del óvalo horizontal inferior.",
                    "Coloca una bebida alta, jarra o florero dentro del óvalo vertical derecho.",
                    "Usa el ángulo recto en L para dejar aire limpio en la esquina superior izquierda."
                )
            )
        ),
        CompositionPreset(
            id = "food_flatlay",
            name = "Cenital Mesa",
            category = PresetCategory.FOOD_CAFE,
            primitives = listOf(
                GuidePrimitive.Circle(0.50f, 0.52f, 0.21f),
                GuidePrimitive.Circle(0.20f, 0.30f, 0.08f),
                GuidePrimitive.Circle(0.80f, 0.72f, 0.08f),
                GuidePrimitive.PointAnchor(0.50f, 0.52f)
            ),
            levelHint = LevelHint.FLATLAY_90,
            tip = PresetTip(
                title = "Flatlay protagonista central",
                recommendedZoom = "1x 50MP",
                lightingTip = "Busca luz difusa pareja (día nublado junto a ventana o cortina traslúcida) para colores fieles sin sombras duras.",
                angleHint = "Cenital exacto a 90° guiado por la diana giroscópica.",
                steps = listOf(
                    "Centra el plato estrella en el círculo grande usando el punto de anclaje central.",
                    "Equilibra las esquinas opuestas con taza, salsa o cubiertos en los círculos pequeños.",
                    "Usa 1x 50MP para mantener geometría recta sin deformar los bordes del plato."
                )
            )
        ),
        CompositionPreset(
            id = "food_center",
            name = "Centro",
            category = PresetCategory.FOOD_CAFE,
            primitives = listOf(
                GuidePrimitive.Circle(0.50f, 0.50f, 0.24f),
                GuidePrimitive.RectFrame(0.16f, 0.16f, 0.84f, 0.84f, 0.04f),
                GuidePrimitive.PointAnchor(0.50f, 0.50f)
            ),
            levelHint = LevelHint.ANY,
            tip = PresetTip(
                title = "Simetría central con margen",
                recommendedZoom = "2x o 1x 50MP",
                lightingTip = "Ideal con luz suave frontal-lateral para destacar arte latte, bowls o platos circulares simétricos.",
                angleHint = "Funciona a 90° cenital o a 45° manteniendo márgenes uniformes.",
                steps = listOf(
                    "Alinea el centro exacto del bowl o taza con el punto ancla central.",
                    "Mantén el borde del plato dentro del círculo y deja libre el marco exterior como aire visual.",
                    "Prueba relación 1:1 o 4:3 en 2x para aislar al sujeto del ruido de la mesa."
                )
            )
        ),
        CompositionPreset(
            id = "food_s_curve",
            name = "Curva S",
            category = PresetCategory.FOOD_CAFE,
            primitives = listOf(
                GuidePrimitive.CubicBezier(
                    startX = 0.74f,
                    startY = 0.90f,
                    control1X = 0.12f,
                    control1Y = 0.72f,
                    control2X = 0.88f,
                    control2Y = 0.34f,
                    endX = 0.28f,
                    endY = 0.12f
                ),
                GuidePrimitive.Circle(0.60f, 0.76f, 0.075f),
                GuidePrimitive.Circle(0.45f, 0.50f, 0.085f),
                GuidePrimitive.Circle(0.52f, 0.28f, 0.06f),
                GuidePrimitive.PointAnchor(0.45f, 0.50f)
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Curva en S para mesas con ritmo",
                recommendedZoom = "1x 50MP o 2x",
                lightingTip = "Usa luz lateral suave desde una ventana para que las sombras acompañen el recorrido sinuoso sobre la mesa.",
                angleHint = "Ángulo 45° o picado medio manteniendo el horizonte en 0°.",
                steps = listOf(
                    "Coloca el plato o taza protagonista en el círculo inferior o central de la S.",
                    "Distribuye salsas, cubiertos, servilletas o bebidas secundarias siguiendo la curva hasta el fondo.",
                    "Deja aire en las esquinas exteriores para que el recorrido en S respire con elegancia."
                )
            )
        ),
        CompositionPreset(
            id = "food_c_curve",
            name = "Curva C",
            category = PresetCategory.FOOD_CAFE,
            primitives = listOf(
                GuidePrimitive.CubicBezier(
                    startX = 0.72f,
                    startY = 0.16f,
                    control1X = 0.08f,
                    control1Y = 0.30f,
                    control2X = 0.08f,
                    control2Y = 0.70f,
                    endX = 0.72f,
                    endY = 0.86f
                ),
                GuidePrimitive.Circle(0.46f, 0.51f, 0.14f),
                GuidePrimitive.Circle(0.28f, 0.31f, 0.048f),
                GuidePrimitive.Circle(0.32f, 0.74f, 0.048f),
                GuidePrimitive.PointAnchor(0.46f, 0.51f)
            ),
            levelHint = LevelHint.FLATLAY_90,
            tip = PresetTip(
                title = "Curva en C con espacio negativo",
                recommendedZoom = "1x 50MP",
                lightingTip = "Haz entrar la luz natural por el lado abierto derecho de la C para iluminar el plato sin proyectar sombra propia.",
                angleHint = "Cenital estricto a 90° guiado por la diana verde salvia.",
                steps = listOf(
                    "Sitúa el bowl, taza o plato principal abrazado dentro del círculo central.",
                    "Acomoda ingredientes, granos, cuchara o croissant bordeando el arco izquierdo de la C.",
                    "Mantén limpia la zona derecha abierta para lograr una estética de revista gastronómica."
                )
            )
        ),

        // 2. Objetos y Productos (9 presets)
        CompositionPreset(
            id = "obj_minimal",
            name = "Minimal",
            category = PresetCategory.OBJECTS,
            primitives = listOf(
                GuidePrimitive.RectFrame(0.30f, 0.26f, 0.70f, 0.74f, 0.02f),
                GuidePrimitive.Line(0.16f, 0.74f, 0.84f, 0.74f),
                GuidePrimitive.PointAnchor(0.50f, 0.50f)
            ),
            levelHint = LevelHint.ANY,
            tip = PresetTip(
                title = "Editorial minimalista con base limpia",
                recommendedZoom = "2x o 3x",
                lightingTip = "Coloca el objeto cerca de una cartulina o pared mate con luz lateral suave para un degradado elegante.",
                angleHint = "Frontal a la altura del objeto o ligeramente picado (15°).",
                steps = listOf(
                    "Apoya la base del perfume, reloj o gadget sobre la línea horizontal inferior.",
                    "Encuadra el cuerpo del producto dentro del rectángulo central dejando aire alrededor.",
                    "Usa 2x o 3x en el Galaxy A56 para eliminar distorsión de perspectiva en líneas rectas."
                )
            )
        ),
        CompositionPreset(
            id = "obj_diagonal",
            name = "Diagonal",
            category = PresetCategory.OBJECTS,
            primitives = listOf(
                GuidePrimitive.Line(0.15f, 0.82f, 0.85f, 0.18f),
                GuidePrimitive.Circle(0.32f, 0.66f, 0.10f),
                GuidePrimitive.Circle(0.68f, 0.34f, 0.10f)
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Eje diagonal dinámico",
                recommendedZoom = "1x 50MP o 2x",
                lightingTip = "Luz lateral dura o de ventana en ángulo rasante resalta texturas de cuero, tela o metal.",
                angleHint = "Cenital parcial (60°) o frontal nivelado a 0°.",
                steps = listOf(
                    "Orienta objetos alargados (zapatillas, gafas, estuches, lápices) siguiendo la línea diagonal.",
                    "Alinea los puntos de mayor detalle o logo con los dos círculos sobre el eje.",
                    "Activa HDR si el producto combina zonas muy oscuras y reflejos metálicos."
                )
            )
        ),
        CompositionPreset(
            id = "obj_frame",
            name = "Marco",
            category = PresetCategory.OBJECTS,
            primitives = listOf(
                GuidePrimitive.RectFrame(0.18f, 0.18f, 0.82f, 0.82f, 0f),
                GuidePrimitive.RectFrame(0.28f, 0.28f, 0.72f, 0.72f, 0f)
            ),
            levelHint = LevelHint.ANY,
            tip = PresetTip(
                title = "Doble marco arquitectónico",
                recommendedZoom = "1x 50MP o 2x",
                lightingTip = "Luz uniforme frontal o lateral limpia; evita sombras proyectadas sobre los bordes del marco.",
                angleHint = "Totalmente paralelo al plano del objeto (0° horizonte o 90° cenital).",
                steps = listOf(
                    "Encuadra una bandeja, caja, libro o ventana en el rectángulo exterior.",
                    "Centra el producto principal dentro del marco interior para crear profundidad editorial.",
                    "Comprueba que las líneas verticales queden paralelas a los bordes con el nivelador."
                )
            )
        ),
        CompositionPreset(
            id = "obj_half_vert",
            name = "1/2 Vert",
            category = PresetCategory.OBJECTS,
            primitives = listOf(
                GuidePrimitive.Line(0.50f, 0.08f, 0.50f, 0.92f),
                GuidePrimitive.Circle(0.28f, 0.50f, 0.12f),
                GuidePrimitive.Circle(0.72f, 0.50f, 0.12f)
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Simetría y contraste 50/50",
                recommendedZoom = "2x o 1x 50MP",
                lightingTip = "Busca un fondo dividido por color, sombra o textura para reforzar el eje central.",
                angleHint = "Nivelado estricto en horizonte 0° para que el eje vertical sea exacto.",
                steps = listOf(
                    "Alinea la línea divisoria vertical con el centro de simetría o separación de dos objetos.",
                    "Ubica cada elemento o detalle clave en los círculos izquierdo y derecho.",
                    "El zoom 2x ayuda a mantener bordes completamente rectos en comparativas de producto."
                )
            )
        ),
        CompositionPreset(
            id = "obj_third_vert",
            name = "1/3 Vert",
            category = PresetCategory.OBJECTS,
            primitives = listOf(
                GuidePrimitive.Line(0.333f, 0.08f, 0.333f, 0.92f),
                GuidePrimitive.RectFrame(0.08f, 0.22f, 0.333f, 0.78f, 0.02f)
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Espacio negativo 1/3 + 2/3",
                recommendedZoom = "1x 50MP o 2x",
                lightingTip = "Dirige la luz hacia el tercio ocupado para que la sombra se extienda suavemente hacia los 2/3 libres.",
                angleHint = "Horizonte en 0°; ideal para formatos 4:3 o 16:9 con espacio para texto.",
                steps = listOf(
                    "Coloca el objeto principal dentro del rectángulo izquierdo hasta la línea de un tercio.",
                    "Mantén los dos tercios derechos despejados (pared lisa, cielo o mesa uniforme).",
                    "Toca el rectángulo izquierdo para fijar enfoque y exposición sobre el producto."
                )
            )
        ),
        CompositionPreset(
            id = "obj_pyramid",
            name = "Pirámide",
            category = PresetCategory.OBJECTS,
            primitives = listOf(
                GuidePrimitive.Polyline(
                    points = listOf(
                        NormalizedPoint(0.50f, 0.22f),
                        NormalizedPoint(0.20f, 0.76f),
                        NormalizedPoint(0.80f, 0.76f)
                    ),
                    closed = true
                ),
                GuidePrimitive.Circle(0.50f, 0.28f, 0.07f),
                GuidePrimitive.Circle(0.26f, 0.70f, 0.09f),
                GuidePrimitive.Circle(0.74f, 0.70f, 0.09f)
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Bodegón piramidal de 3 alturas",
                recommendedZoom = "2x o 1x 50MP",
                lightingTip = "Ilumina lateralmente a 45° para que los envases del frente no tapen de luz al producto más alto.",
                angleHint = "A la altura media del set con horizonte bloqueado en 0°.",
                steps = listOf(
                    "Sitúa el frasco o producto más alto (o elevado sobre un libro/caja) en el vértice superior.",
                    "Coloca dos piezas medianas o bajas en los círculos de la base izquierda y derecha.",
                    "Dispara en 2x para compactar los tres planos con estética de catálogo."
                )
            )
        ),
        CompositionPreset(
            id = "obj_golden_spiral",
            name = "Espiral",
            category = PresetCategory.OBJECTS,
            primitives = listOf(
                GuidePrimitive.RectFrame(0.05f, 0.05f, 0.95f, 0.95f, 0f),
                GuidePrimitive.Line(0.606f, 0.05f, 0.606f, 0.95f),
                GuidePrimitive.Line(0.606f, 0.606f, 0.95f, 0.606f),
                GuidePrimitive.Arc(0.606f, 0.95f, 0.556f, 0.90f, 180f, 90f),
                GuidePrimitive.Arc(0.606f, 0.606f, 0.344f, 0.556f, 270f, 90f),
                GuidePrimitive.Arc(0.737f, 0.606f, 0.213f, 0.344f, 0f, 90f),
                GuidePrimitive.Arc(0.737f, 0.737f, 0.131f, 0.213f, 90f, 90f),
                GuidePrimitive.Arc(0.687f, 0.737f, 0.081f, 0.131f, 180f, 90f),
                GuidePrimitive.Arc(0.687f, 0.687f, 0.050f, 0.081f, 270f, 90f),
                GuidePrimitive.Circle(0.700f, 0.695f, 0.045f),
                GuidePrimitive.PointAnchor(0.700f, 0.695f)
            ),
            levelHint = LevelHint.ANY,
            tip = PresetTip(
                title = "Espiral Áurea (Proporción Fibonacci)",
                recommendedZoom = "1x 50MP o 2x",
                lightingTip = "Aprovecha una sombra curva, pliegue de tela o haz de luz natural que recorra el arco exterior hacia el punto focal.",
                angleHint = "Funciona en 45°, frontal nivelado o cenital 90°.",
                steps = listOf(
                    "Coloca el detalle más importante (logo, esfera de reloj, flor o producto) dentro del ojo áureo inferior derecho.",
                    "Deja que el fondo, las sombras o elementos secundarios acompañen la curva amplia superior izquierda.",
                    "Enfoca tocando exactamente el ojo de la espiral para guiar la mirada de forma natural."
                )
            )
        ),
        CompositionPreset(
            id = "obj_phi_grid",
            name = "Áurea Phi",
            category = PresetCategory.OBJECTS,
            primitives = listOf(
                GuidePrimitive.Line(0.382f, 0.04f, 0.382f, 0.96f),
                GuidePrimitive.Line(0.618f, 0.04f, 0.618f, 0.96f),
                GuidePrimitive.Line(0.04f, 0.382f, 0.96f, 0.382f),
                GuidePrimitive.Line(0.04f, 0.618f, 0.96f, 0.618f),
                GuidePrimitive.Circle(0.382f, 0.382f, 0.032f),
                GuidePrimitive.Circle(0.618f, 0.382f, 0.032f),
                GuidePrimitive.Circle(0.382f, 0.618f, 0.032f),
                GuidePrimitive.Circle(0.618f, 0.618f, 0.032f)
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Cuadrícula Áurea (1 : 0.618 : 1)",
                recommendedZoom = "2x o 1x 50MP",
                lightingTip = "Luz lateral controlada que marque el contorno del objeto sobre las líneas centrales más equilibradas que los tercios.",
                angleHint = "Horizonte recto a 0° para alinear bordes verticales del producto.",
                steps = listOf(
                    "Alinea la etiqueta o arista principal del objeto en uno de los 4 cruces áureos (más cercanos al centro que la regla de tercios).",
                    "Aprovecha las franjas exteriores amplias para crear composiciones limpias sin que el producto se sienta pegado al borde.",
                    "Ideal para frascos, perfumes, tecnología y bodegones minimalistas."
                )
            )
        ),
        CompositionPreset(
            id = "obj_radial",
            name = "Radial",
            category = PresetCategory.OBJECTS,
            primitives = listOf(
                GuidePrimitive.Circle(0.50f, 0.50f, 0.14f),
                GuidePrimitive.Circle(0.50f, 0.50f, 0.28f),
                GuidePrimitive.Circle(0.50f, 0.50f, 0.42f),
                GuidePrimitive.Line(0.50f, 0.08f, 0.50f, 0.92f),
                GuidePrimitive.Line(0.08f, 0.50f, 0.92f, 0.50f),
                GuidePrimitive.Line(0.203f, 0.203f, 0.797f, 0.797f),
                GuidePrimitive.Line(0.797f, 0.203f, 0.203f, 0.797f),
                GuidePrimitive.PointAnchor(0.50f, 0.50f)
            ),
            levelHint = LevelHint.FLATLAY_90,
            tip = PresetTip(
                title = "Simetría radial y círculos concéntricos",
                recommendedZoom = "1x 50MP o 2x",
                lightingTip = "Busca iluminación pareja y difusa para mantener reflejos equilibrados alrededor de todo el círculo.",
                angleHint = "Estrictamente perpendicular (90° cenital o frontal exacto) para evitar que los círculos se vuelvan óvalos.",
                steps = listOf(
                    "Centra el núcleo del reloj, taza, flor, plato o lente exactamente en el punto ancla central.",
                    "Ajusta la distancia hasta que el contorno exterior coincida con uno de los tres anillos concéntricos.",
                    "Usa los radios a 45° para alinear manecillas, pétalos o elementos que irradian desde el centro."
                )
            )
        ),

        // 3. Personas (6 presets)
        CompositionPreset(
            id = "ppl_full_body",
            name = "Cuerpo",
            category = PresetCategory.PEOPLE,
            primitives = listOf(
                GuidePrimitive.Circle(0.50f, 0.26f, 0.07f),
                GuidePrimitive.Arc(0.50f, 0.42f, 0.16f, 0.10f, 180f, 180f),
                GuidePrimitive.Line(0.24f, 0.92f, 0.76f, 0.92f)
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Cuerpo completo proporcionado",
                recommendedZoom = "1x 50MP o 0.5x",
                lightingTip = "En exterior busca sombra abierta o luz de última hora; evita sol cenital que marca ojeras.",
                angleHint = "Sostén el teléfono a la altura del pecho o cintura de la persona (0° nivelado) para estilizar.",
                steps = listOf(
                    "Encuadra la cabeza en el círculo superior dejando aire por encima para no cortar el entorno.",
                    "Alinea los hombros con el arco y haz que el calzado roce la línea inferior al 92%.",
                    "Usa 1x para proporciones naturales; cambia a 0.5x en espacios estrechos o arquitectura."
                )
            )
        ),
        CompositionPreset(
            id = "ppl_portrait",
            name = "Retrato",
            category = PresetCategory.PEOPLE,
            primitives = listOf(
                GuidePrimitive.Line(0.22f, 0.333f, 0.78f, 0.333f),
                GuidePrimitive.Oval(0.50f, 0.36f, 0.14f, 0.17f),
                GuidePrimitive.Arc(0.50f, 0.76f, 0.32f, 0.22f, 190f, 160f)
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Retrato medio con ojos en tercio",
                recommendedZoom = "2x o 3x",
                lightingTip = "Gira a la persona 45° hacia una ventana o reflector claro para lograr brillo vivo en los ojos.",
                angleHint = "A la altura exacta de los ojos con nivelador en horizonte 0°.",
                steps = listOf(
                    "Sitúa los ojos exactamente sobre la línea horizontal del tercio superior.",
                    "Encuadra el rostro en el óvalo y los hombros siguiendo el arco inferior.",
                    "El zoom 2x del Galaxy A56 favorece rasgos faciales sin deformar nariz ni orejas."
                )
            )
        ),
        CompositionPreset(
            id = "ppl_cafe_seat",
            name = "En Café",
            category = PresetCategory.PEOPLE,
            primitives = listOf(
                GuidePrimitive.Oval(0.34f, 0.46f, 0.17f, 0.26f),
                GuidePrimitive.Circle(0.70f, 0.66f, 0.12f),
                GuidePrimitive.Line(0.45f, 0.54f, 0.62f, 0.62f)
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Lifestyle sentado en cafetería",
                recommendedZoom = "1x 50MP o 2x",
                lightingTip = "Siéntate junto a un ventanal y ubica a la persona mirando suavemente hacia la luz natural.",
                angleHint = "Altura de ojos sentado, horizonte recto en 0°.",
                steps = listOf(
                    "Ubica a la persona sentada dentro del óvalo izquierdo.",
                    "Encuadra la taza, libro o postre sobre la mesa dentro del círculo derecho en primer plano.",
                    "Toca el rostro para priorizar enfoque y piel natural en el sensor principal de 50 MP."
                )
            )
        ),
        CompositionPreset(
            id = "ppl_duo",
            name = "Pareja",
            category = PresetCategory.PEOPLE,
            primitives = listOf(
                GuidePrimitive.Circle(0.36f, 0.34f, 0.08f),
                GuidePrimitive.Arc(0.36f, 0.66f, 0.20f, 0.22f, 185f, 170f),
                GuidePrimitive.Circle(0.64f, 0.34f, 0.08f),
                GuidePrimitive.Arc(0.64f, 0.66f, 0.20f, 0.22f, 185f, 170f)
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Retrato equilibrado en dúo",
                recommendedZoom = "1x 50MP o 2x",
                lightingTip = "Usa luz pareja frontal-lateral (sombra o ventana amplia) para iluminar ambos rostros por igual.",
                angleHint = "A la altura del pecho-hombros con horizonte nivelado a 0°.",
                steps = listOf(
                    "Alinea ambas cabezas en los círculos superiores manteniendo cercanía natural entre hombros.",
                    "Evita que un rostro quede mucho más adelantado que el otro para mantener ambos nítidos.",
                    "Usa el disparador por volumen para capturar gestos espontáneos sin mover el encuadre."
                )
            )
        ),
        CompositionPreset(
            id = "ppl_pyramid",
            name = "Triángulo",
            category = PresetCategory.PEOPLE,
            primitives = listOf(
                GuidePrimitive.Polyline(
                    points = listOf(
                        NormalizedPoint(0.50f, 0.16f),
                        NormalizedPoint(0.16f, 0.90f),
                        NormalizedPoint(0.84f, 0.90f)
                    ),
                    closed = true
                ),
                GuidePrimitive.Line(0.34f, 0.333f, 0.66f, 0.333f),
                GuidePrimitive.Oval(0.50f, 0.31f, 0.10f, 0.12f)
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Triángulo piramidal de retrato clásico",
                recommendedZoom = "2x o 1x 50MP",
                lightingTip = "Iluminación lateral a 45° (estilo Rembrandt o ventana lateral) que esculpa rostro y hombros con volumen.",
                angleHint = "A la altura del pecho u ojos con horizonte nivelado en 0°.",
                steps = listOf(
                    "Coloca la cabeza en el vértice superior con los ojos alineados sobre la línea horizontal.",
                    "Pide a la persona apoyar codos, manos o rodillas abriendo la silueta hacia la base ancha del triángulo.",
                    "Esta pose clásica transmite seguridad y estabilidad inmediata en retratos sentados o de medio cuerpo."
                )
            )
        ),
        CompositionPreset(
            id = "ppl_look_space",
            name = "Mirada 1/3",
            category = PresetCategory.PEOPLE,
            primitives = listOf(
                GuidePrimitive.Oval(0.34f, 0.34f, 0.11f, 0.14f),
                GuidePrimitive.Arc(0.34f, 0.74f, 0.25f, 0.22f, 185f, 170f),
                GuidePrimitive.Line(0.18f, 0.333f, 0.86f, 0.333f),
                GuidePrimitive.PointAnchor(0.38f, 0.333f)
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Regla de la mirada con espacio narrativo",
                recommendedZoom = "2x o 3x",
                lightingTip = "Ubica la fuente de luz hacia el lado derecho (hacia donde mira la persona) para un retrato cinematográfico.",
                angleHint = "Altura exacta de los ojos, horizonte en 0°.",
                steps = listOf(
                    "Encuadra el perfil o tres cuartos de la persona en el óvalo del tercio izquierdo.",
                    "Pídele que mire hacia la derecha siguiendo la línea horizontal para dejar aire narrativo delante de su mirada.",
                    "Usa 2x para desenfocar suavemente el fondo y centrar toda la atención en los ojos."
                )
            )
        ),

        // 4. Paisajes y Arquitectura (3 presets)
        CompositionPreset(
            id = "land_golden_tri",
            name = "Simetría",
            category = PresetCategory.LANDSCAPE,
            primitives = listOf(
                GuidePrimitive.Line(0.04f, 0.96f, 0.96f, 0.04f),
                GuidePrimitive.Line(0.04f, 0.04f, 0.64f, 0.36f),
                GuidePrimitive.Line(0.96f, 0.96f, 0.36f, 0.64f),
                GuidePrimitive.Circle(0.64f, 0.36f, 0.04f),
                GuidePrimitive.PointAnchor(0.64f, 0.36f),
                GuidePrimitive.Circle(0.36f, 0.64f, 0.04f),
                GuidePrimitive.PointAnchor(0.36f, 0.64f)
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Simetría Dinámica — Triángulos Áureos",
                recommendedZoom = "0.5x o 1x 50MP",
                lightingTip = "En hora dorada o arquitectura con sombras marcadas, alinea los haces de luz con la diagonal principal.",
                angleHint = "Horizonte recto a 0°; las perpendiculares forman 90° exactos en formato 4:3.",
                steps = listOf(
                    "Alinea escaleras, fachadas, laderas o barandas en paralelo a la diagonal barroca principal.",
                    "Sitúa el sujeto o punto de mayor contraste en uno de los dos ojos de intersección perpendiculares.",
                    "Activa HDR en el Galaxy A56 cuando combines cielo brillante y arquitectura en sombra."
                )
            )
        ),
        CompositionPreset(
            id = "land_leading_lines",
            name = "Líneas Guía",
            category = PresetCategory.LANDSCAPE,
            primitives = listOf(
                GuidePrimitive.Line(0.04f, 0.42f, 0.96f, 0.42f),
                GuidePrimitive.Line(0.06f, 0.06f, 0.50f, 0.42f),
                GuidePrimitive.Line(0.94f, 0.06f, 0.50f, 0.42f),
                GuidePrimitive.Line(0.14f, 0.96f, 0.50f, 0.42f),
                GuidePrimitive.Line(0.86f, 0.96f, 0.50f, 0.42f),
                GuidePrimitive.Circle(0.50f, 0.42f, 0.055f),
                GuidePrimitive.PointAnchor(0.50f, 0.42f)
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Perspectiva de un punto y líneas convergentes",
                recommendedZoom = "0.5x (Ultra Gran Angular) o 1x",
                lightingTip = "Usa luz rasante o reflejos en el suelo tras lluvia para potenciar la profundidad hacia el punto de fuga.",
                angleHint = "Párate justo en el eje central y bloquea el nivelador de horizonte en 0°.",
                steps = listOf(
                    "Ubica el punto de fuga de un pasillo, calle, puente o camino dentro del círculo central.",
                    "Haz coincidir bordes de paredes, aceras o rieles con las cuatro diagonales que convergen al centro.",
                    "Prueba el lente 0.5x del Galaxy A56 desde un ángulo bajo para exagerar la V invertida y crear drama."
                )
            )
        ),
        CompositionPreset(
            id = "land_arch_frame",
            name = "Arco",
            category = PresetCategory.LANDSCAPE,
            primitives = listOf(
                GuidePrimitive.Line(0.15f, 0.92f, 0.15f, 0.42f),
                GuidePrimitive.Line(0.85f, 0.92f, 0.85f, 0.42f),
                GuidePrimitive.Arc(0.50f, 0.42f, 0.35f, 0.30f, 180f, 180f),
                GuidePrimitive.RectFrame(0.34f, 0.40f, 0.66f, 0.74f, 0.03f),
                GuidePrimitive.PointAnchor(0.50f, 0.56f)
            ),
            levelHint = LevelHint.HORIZON,
            tip = PresetTip(
                title = "Marco dentro del marco (Arco / Portal)",
                recommendedZoom = "1x 50MP o 2x",
                lightingTip = "Toca el rectángulo interior para medir la luz del fondo y dejar el arco en primer plano como silueta elegante.",
                angleHint = "Frontal perpendicular al arco con horizonte exactamente en 0°.",
                steps = listOf(
                    "Encuadra una puerta, ventana, arco arquitectónico o ramas formando el portal exterior.",
                    "Sitúa una persona, edificio o paisaje protagonista dentro del rectángulo central.",
                    "Usa 2x dando dos pasos atrás para comprimir el fondo y hacer que el sujeto llene mejor el marco."
                )
            )
        )
    )

    val defaultPreset: CompositionPreset = allPresets.first { it.id == "food_triangle_1" }

    fun findById(id: String): CompositionPreset? = allPresets.firstOrNull { it.id == id }

    fun presetsFor(
        category: PresetCategory,
        favoriteIds: Set<String>
    ): List<CompositionPreset> = when (category) {
        PresetCategory.FAVORITES -> allPresets.filter { it.id in favoriteIds }
        else -> allPresets.filter { it.category == category }
    }
}
