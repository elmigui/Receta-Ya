
Subdirección de Diseño Instruccional
2025 1
Evaluación Parcial N°3
Integración y Despliegue de Soluciones Cloud
Instrucciones y pauta de evaluación  
Estudiante

Sigla Nombre Asignatura Tiempo Asignado % Ponderación
JVY0101 Java: Diseño y Construcción de Soluciones nativas en Nube 2 horas pedagógicas 40%

1.  Instrucciones generales  
    Descripción  
    ▪ La Evaluación Parcial 3 consiste en un encargo, mediante la entrega del código de los diferentes componentes del sistema desarrollado, y su
    presentación mediante la elaboración de un video. Ambos son elaborados en parejas.
    ▪ Las/los estudiantes aplican las correcciones indicadas por el/la docente en los microservicios desarrollados en la evaluación parcial anterior,
    y resuelven cualquier otro problema detectado durante el desarrollo y las pruebas. Además, implementan una función serverless, utilizan una
    cola y un API Gateway, demostrando la integración y el correcto funcionamiento del sistema desplegado.

▪ Medirá los siguientes Indicadores de Logro:
o IL3.1 Construye imágenes de contenedores utilizando Docker, siguiendo lineamientos de eficiencia y seguridad, para su despliegue en
entornos cloud.
o IL3.2. Configura pipelines CI/CD en una plataforma de integración continua, para el despliegue de servicios, garantizando calidad y
trazabilidad.
o IL3.3 Gestiona componentes en nube, configurando recursos, servicios y escalabilidad automática, en el contexto de una solución
empresarial distribuida.

Subdirección de Diseño Instruccional
2025 2
o IL3.4 Diseña soluciones serverless aplicadas a un contexto empresarial, considerando la exposición de servicios mediante API Gateway y
la integración de sistemas con servicios asíncronos de colas.
o IL3.5 Implementa tecnologías FaaS configurando servicios para construir aplicaciones basadas en colas, integrando componentes
serverless en arquitecturas distribuidas y escalables, aplicadas a un contexto empresarial.
▪ La distribución de los porcentajes en esta evaluación es la siguiente:

Evaluación Tipo de situación
evaluativa
Distribución de porcentajes
en el ET
Individual/Grupal
Evaluación Parcial N°3
(40%)
Encargo 50% Parejas
Presentación 50% Parejas
Total 100%

▪ El tiempo asignado para desarrollar esta evaluación es de 3 semanas para la elaboración del encargo y de la presentación.
▪ Las/los estudiantes inician el trabajo del encargo en el Taller de Proyectos (Taite 7), pero deben finalizarlo junto a presentación en su tiempo
de trabajo personal.

Instrucciones específicas de la Evaluación

Ítem I: Consideraciones para el encargo:

El encargo corresponde a la entrega del código de los diferentes componentes del sistema desarrollado, que debe incluir los siguientes apartados:
1. Los repositorios deben incluir archivos Dockerfile funcionales y optimizados para cada microservicio, asegurando que puedan ser
   construidos y ejecutados correctamente, siguiendo buenas prácticas de Docker (IE1)
2. Los repositorios deben contar con archivos de configuración para los pipelines de CI/CD (por ejemplo, .github/workflows/ci-cd.yml
   o .gitlab-ci.yml) que automaticen el build, test y despliegue de uno o varios microservicios en el entorno cloud seleccionado (IE4)
3. Los pipelines deben incluir etapas específicas para la provisión y configuración de los servicios en la nube utilizados por el sistema (como
   bases de datos, colas o almacenamiento), usando scripts, comandos o archivos de infraestructura como código (IE5)

Subdirección de Diseño Instruccional
2025 3
4. Los repositorios deben contener los archivos necesarios para inicializar y administrar un clúster de Docker Swarm, incluyendo archivos
   docker-compose.yml adaptados, scripts de inicialización y documentación clara en el README.md sobre cómo añadir nodos manager y
   worker, y desplegar servicios distribuidos (IE7)
5. Se debe hacer entrega del código fuente de al menos una función serverless (FaaS), junto con archivos de configuración e instrucciones
   para su despliegue y prueba, de acuerdo a los requerimientos funcionales (IE10)
   Los aspectos formales son:
   • Formato: el encargo corresponde al código fuente de todos los componentes desarrollados. Debe ser entregado como varios enlaces a
   Github.
   • Medio de entrega: Copiar el enlace de los repositorios de Github en AVA y enviar copia al correo del docente, en el plazo de entrega
   establecido.

Los materiales, herramientas o insumos que se requieren para realizar esta evaluación:
• Materiales y contenidos académicos proporcionados durante el curso, incluyendo especificaciones técnicas, análisis previos y guías de
referencia.  
• Computadores disponibles en taller de proyectos (TAITE 7)


Ítem II: Consideraciones para la Presentación:

• La presentación se realiza a través de la elaboración de un video, que debe incluir los siguientes elementos:
1. Muestra cómo se construyen e inician los contenedores Docker en tu entorno local. Verifica y demuestra el acceso a los endpoints de
   cada microservicio usando, por ejemplo, el navegador o Postman (IE2)
2. Explica brevemente el contenido y la estructura del archivo docker-compose.yml, destacando cómo permite levantar varias imágenes y
   desplegar múltiples contenedores. Realiza el despliegue utilizando Docker Swarm y muestra los servicios corriendo (IE3)
3. Muestra el pipeline CI/CD en acción: inicia un commit/push, observa la ejecución automática del pipeline (build, test y despliegue) y
   demuestra que el microservicio queda funcional y accesible en la nube tras el despliegue (IE6)
4. Demuestra cómo se ajusta dinámicamente el número de réplicas de los servicios en Docker Swarm. Presenta en consola el escalado
   hacia arriba o hacia abajo y verifica que los servicios siguen funcionando (IE8)

Subdirección de Diseño Instruccional
2025 4
5. Explica las decisiones técnicas tomadas al configurar y gestionar el clúster Docker Swarm. Justifica cómo esas decisiones abordan la
   escalabilidad, disponibilidad y mantenibilidad, usando ejemplos de tu despliegue (IE9)
6. Muestra la creación de una cola en un servicio cloud (por ejemplo, AWS SQS, Azure Queue). Explica su propósito y cómo dará respuesta
   a un requerimiento del sistema (IE11)
7. Explica y demuestra cómo se configuró un API Gateway para proteger el backend, mostrando su integración con los microservicios y
   controlando el acceso externo (IE12)
8. Presenta el diseño e integración de una función serverless (por ejemplo, Lambda, Cloud Function), mostrando cómo se conecta con los
   microservicios u otros servicios cloud, e ilustra con un ejemplo su ejecución (IE13)
9. Demuestra cómo los componentes productores y consumidores interactúan a través de la cola creada, mostrando la transmisión de
   mensajes de extremo a extremo en la nube (IE14)
10. Realiza una prueba que recorra el flujo completo de la solución, desde una petición externa hasta la respuesta final, pasando por los
    microservicios, colas, funciones serverless, etc. Valida tanto la escalabilidad como la respuesta y funcionamiento del sistema en
    condiciones reales (IE15)
    Los aspectos formales son:
    • El video debe tener entre 3 y 8 minutos de duración.  
    • Archivo mp4 o formato similar.  
    • Es obligatorio que como narrador aparezca la voz de los estudiantes que elaborarán el video. No es obligatorio aparecer en primera
    persona. Esta debe escucharse claramente, tener un volumen y modulación adecuada.  
    • La información presentada en el video debe tener un orden e hilo conductor, haciendo uso de un lenguaje técnico (IE16)  
    • El video debe tener un sonido claro, sin ruido ambiente de fondo (se sugiere grabar con audífonos con micrófono integrado, ya que
    aíslan el ruido externo y amplifican la voz) (IE17)  
    • Pueden usar el editor de video de su preferencia, pero se sugieren Kaltura, Canva o Teams.  
    • Medio de entrega: Subir archivo en el AVA y enviar copia al correo del docente, en el plazo de entrega.
    Los materiales, herramientas o insumos que se requieren para realizar esta evaluación:
    • Materiales y contenidos académicos proporcionados durante el curso, incluyendo especificaciones técnicas, análisis previos y guías de
    referencia.  
    • Computadores disponibles en taller de proyectos (TAITE 7)


Subdirección de Diseño Instruccional
2025 5
3.Pauta de Evaluación  
Categoría % logro Descripción niveles de logro
Muy buen desempeño 100% Demuestra un desempeño destacado, evidenciando el logro de todos los aspectos evaluados en el indicador.  
Buen desempeño 80% Demuestra un alto desempeño del indicador, presentando pequeñas omisiones, dificultades y/o errores.
Desempeño aceptable  60% Demuestra un desempeño competente, evidenciando el logro de los elementos básicos del indicador, pero con
omisiones, dificultades o errores.
Desempeño incipiente  30% Presenta importantes omisiones, dificultades o errores en el desempeño, que no permiten evidenciar los
elementos básicos del logro del indicador, por lo que no puede ser considerado competente.
Desempeño no logrado 0% Presenta ausencia o incorrecto desempeño.

Indicador de Evaluación
Categorías de Respuesta Ponderación
Indicador de
Evaluación Muy buen desempeño
100%
Buen desempeño
80%
Desempeño aceptable
60%
Desempeño incipiente
30%
Desempeño no logrado
0%
Dimensión: Encargo
IE1. Construye un Dockerfile
funcional y optimizado, que
genera correctamente una
imagen del microservicio
El Dockerfile construido es claro,
funcional y altamente
optimizado, siguiendo buenas
prácticas de eficiencia y
seguridad. Permite generar
imágenes reproducibles y livianas
que se ejecutan correctamente y
exponen los endpoints esperados
El Dockerfile construido
es funcional y
mayormente
optimizado, con leves
omisiones en buenas
prácticas o detalles de
eficiencia
El Dockerfile construido
es funcional, pero
presenta errores
menores, pasos
innecesarios o falta de
optimización
El Dockerfile construido
permite construir la
imagen pero con
errores relevantes, o la
imagen resultante es
pesada, insegura o
difícil de mantener
No presenta Dockerfile,
o este no permite
construir una imagen
funcional del
microservicio
10%
IE4. Configura correctamente
un pipeline de CI/CD que
permita desplegar uno o varios
microservicios en un entorno
en la nube
El pipeline de CI/CD configurado
está completamente
automatizado y documentado.
Permite el build, test y despliegue
de uno o varios microservicios en
la nube sin intervención manual,
con integración continua fluida y
trazabilidad
El pipeline está
correctamente
configurado y
automatiza el
despliegue, aunque
requiere ajustes
menores o
documentación
adicional


El pipeline configurado
ejecuta las etapas
básicas, pero con
procesos parcialmente
automatizados, faltan
etapas relevantes o
documentación clara
El pipeline configurado
tiene errores
importantes o requiere
de mucha intervención
manual para completar
el proceso de
despliegue
No existe pipeline de
CI/CD, o su
configuración es
incorrecta e inutilizable
10%

Subdirección de Diseño Instruccional
2025 6
IE5. Incluye etapas en el
pipeline que permitan
configurar los servicios en la
nube que utilizará el sistema.
El pipeline incluye y documenta
todas las etapas necesarias para
la provisión y configuración
automatizada de servicios cloud
(bases de datos, colas,
almacenamiento, etc.),
asegurando integración y
funcionamiento correcto
El pipeline incluye la
mayoría de las etapas
cloud requeridas, pero
omite o documenta
superficialmente algún
componente
Incluye etapas básicas
de configuración de
servicios en la nube,
pero falta
automatización
completa o cobertura
de todos los servicios
necesarios
Incluye pocas etapas
cloud o con errores que
dificultan la integración
y funcionamiento de los
servicios
No incluye etapas para
configurar servicios en
la nube, o estas no
funcionan
10%
IE7. Configura un clúster de
Docker Swarm, integrando
nodos manager y worker, y
despliega servicios distribuidos
utilizando archivos de definición
apropiados.
El clúster Docker Swarm está
correctamente configurado, con
integración de nodos manager y
worker y despliegue exitoso de
servicios distribuidos usando
archivos de definición bien
estructurados y documentados
El clúster configuradp
está bien configurado y
funcional, pero existe
alguna omisión menor o
mejora pendiente en la
administración o
documentación
El clúster configurado
funciona de forma
básica, pero con errores
en la integración de
nodos o en la estructura
de archivos de
despliegue
El clúster configurado
presenta errores graves
o la administración de
nodos y servicios es
deficiente
No configura ni
administra un clúster
Docker Swarm funcional
10%
IE10. Diseña funciones
serverless (FaaS) en el sistema
que respondan a
funcionalidades, asegurando la
correcta implementación de la
tecnología FaaS.
Diseña funciones serverless
alineadas a requerimientos
funcionales del sistema,
asegurando correcta integración,
documentación y despliegue, así
como buen uso de prácticas de
FaaS
Diseña funciones
serverless funcionales y
correctas, con leves
omisiones en la
integración o
documentación
Diseña funciones
serverless básicas, pero
con errores menores,
falta de integración
completa o
documentación
insuficiente
Las funciones serverless
diseñadas presentan
errores importantes o
no están alineadas al
requerimiento funcional
No diseña funciones
serverless funcionales
en el sistema
10%
Dimensión: Presentación
IE2. Genera contenedores
Docker en entorno local,
validando su funcionamiento y
acceso a endpoints.
Genera contenedores Docker de
todos los microservicios en
entorno local, validando
exitosamente el acceso a los
endpoints y demostrando
funcionamiento correcto
Genera la mayoría de
los contenedores y
valida acceso a la
mayoría de los
endpoints, con leves
omisiones o detalles
menores
Genera algunos
contenedores y accede
a algunos endpoints,
pero existen omisiones
o problemas menores
Genera contenedores
de manera parcial y no
logra validar
correctamente el
acceso a los endpoints
No genera
contenedores
funcionales ni valida
acceso a endpoints
5%
IE3. Genera un archivo Docker
Compose compatible con
Docker Swarm, que permita
levantar varias imágenes en
diferentes contenedores
correspondientes a varios
microservicios del sistema.
El archivo Docker Compose
generado está correctamente
estructurado y permite desplegar
todos los microservicios en
diferentes contenedores bajo
Docker Swarm, sin errores
El archivo Docker
Compose generado
permite desplegar la
mayoría de los
microservicios, con
leves omisiones o
ajustes menores
requeridos
El archivo Docker
Compose generado
permite desplegar
algunos servicios, pero
el archivo Compose
tiene omisiones o
problemas en la
configuración
El archivo Docker
Compose generado es
incompleto o presenta
errores graves que
impiden el despliegue
correcto
No presenta archivo
Docker Compose
funcional para Swarm
5%
IE6. Ejecuta correctamente los
pipelines de CI/CD, logrando
que uno o varios microservicios
queden funcionales en la nube.
Ejecuta pipelines de CI/CD que
despliegan correctamente todos
los microservicios, demostrando
su funcionamiento completo en
la nube
Ejecuta pipelines
funcionales para la
mayoría de los
microservicios, con
leves detalles a mejorar
Ejecuta pipelines
básicos que dejan
algunos microservicios
funcionales, pero con
omisiones
Ejecuta pipelines de
manera parcial, con
errores que afectan la
funcionalidad en la
nube
No ejecuta pipelines de
CI/CD o los
microservicios no
quedan funcionales en
la nube
5%
IE8. Implementa la escalabilidad
de servicios en Docker Swarm,
ajustando el número de réplicas
Implementa la escalabilidad de
servicios en Docker Swarm
ajustando dinámicamente el
número de réplicas en los
Implementa
escalabilidad de
servicios en Docker
Swarm en la mayoría de
Implementa
escalabilidad básica en
algunos servicios, pero
Impmementa la
escalabilidad de
servicios en Docker
Swarm, ajustando
No implementa
escalabilidad ni ajusta
réplicas en los servicios
5%

Subdirección de Diseño Instruccional
2025 7
según distintos escenarios de
carga.
servicios, demostrando
escalabilidad eficiente y
funcionamiento bajo distintos
escenarios de carga
los servicios, con leves
detalles por mejorar
con omisiones o
limitaciones
réplicas de manera
limitada o con errores
relevantes en la
configuración
IE9. Argumenta las decisiones
técnicas tomadas en la
configuración y gestión del
clúster, indicando cómo su
solución responde a los
requisitos de escalabilidad,
disponibilidad y mantenibilidad
en un contexto empresarial.
Argumenta sólidamente todas las
decisiones técnicas, justificando
cómo la configuración del clúster
satisface los requisitos de
escalabilidad, disponibilidad y
mantenibilidad
Argumenta la mayoría
de las decisiones
técnicas, aunque alguna
justificación es
superficial o incompleta
Argumenta de forma
básica las decisiones,
pero sin profundizar en
los requisitos o con
omisiones en algún
aspecto clave
La argumentación es
confusa, débil o no
abarca los criterios
principales
No argumenta las
decisiones técnicas
tomadas en la
configuración del
clúster
5%
IE11. Define una cola en un
servicio en la nube, que permita
dar respuesta a un
requerimiento de manera
asíncrona.
Define una cola en la nube,
demostrando su uso efectivo
para gestionar un requerimiento
asíncrono con documentación
clara
Define una cola y la
utiliza correctamente en
la mayoría de los casos,
con leves detalles a
mejorar
Define una cola y la usa
de manera básica, pero
con omisiones o
problemas de
integración
Define una cola
parcialmente o con
errores importantes
No crea ni define una
cola asíncrona en la
nube
6%
IE12. Implementa un API
Gateway en el sistema para
proteger los componentes del
backend.
Implementa correctamente un
API Gateway, controlando el
acceso y protegiendo todos los
componentes del backend
Implementa el API
Gateway y protege la
mayoría de los
componentes, con
detalles menores a
ajustar
Implementa el API
Gateway pero cubre
sólo los componentes
principales o con
omisiones
Implementa el API
Gateway con errores o
protección insuficiente
No implementa un API
Gateway o su
configuración es
incorrecta
4%
IE13. Integra funciones
serverless (FaaS) en el sistema,
conectándolas con
microservicios u otros servicios
en la nube.
Integra correctamente funciones
serverless con microservicios u
otros servicios cloud,
demostrando interacción
funcional y documentación
La integración de
funciones serverless es
funcional en la mayoría
de los casos, con leves
omisiones
Integra funciones
serverless de manera
básica, pero con errores
menores o integración
incompleta
La integración es
deficiente o presenta
problemas importantes
No integra funciones
serverless en el sistema 5%
IE14. Crea una cola en un
servicio en la nube, conectando
a ella componentes
productores y consumidores de
mensajes.
Crea una cola en la nube,
conectando correctamente
componentes productores y
consumidores, y demostrando el
flujo de mensajes end-to-end
Crea una cola en la
nube, conectando
productores y
consumidores de
manera funcional, con
leves detalles a mejorar
Crea una cola en la
nube, y la integra de
manera básica, pero la
comunicación tiene
omisiones o
limitaciones
Crea una cola en la
nube, y la integra la cola
parcialmente o con
errores relevantes
No crea ni conecta una
cola funcional con
productores y
consumidores
2%
IE15. Demuestra el
funcionamiento de la
arquitectura distribuida
mediante pruebas de extremo a
extremo, validando
escalabilidad y respuesta.



Demuestra el funcionamiento de
la arquitectura realizando
pruebas completas de extremo a
extremo, demostrando la
escalabilidad y correcta respuesta
de todo el sistema distribuido
bajo distintas condiciones
Demuestra
funcionamiento de la
arquitectura end-to-end
en la mayoría de los
casos, con leves
omisiones
Demuestra el
funcionamiento de la
arquitectura realizando
pruebas básicas end-to
end, pero con cobertura
parcial o resultados
incompletos
Demuestra el
funcionamiento de la
arquitectura realizando
pruebas incompletas o
con errores relevantes
No demuestra pruebas
de extremo a extremo
del sistema distribuido
3%
IE16. Elabora la presentación en
un video, donde se aprecia la
información en orden y con un
hilo conductor y utilizando un
lenguaje técnico.   
El video elaborado para la
presentación está claramente
estructurado, con introducción,
desarrollo y cierre. El contenido
El video elaborado para
la presentación tiene
orden general y
lenguaje técnico
correcto, aunque

El video elaborado para
la presentación
transmite las ideas
principales, pero con
El video elaborado para
la presentación
presenta información
desordenada o
El video elaborado para
la presentación no
presenta una estructura
reconocible ni lenguaje
3%
es coherente, fluido, con uso
adecuado del lenguaje técnico.
algunas secciones
podrían mejorar en
claridad o profundidad.
fallos en el orden,
transiciones o en el uso
del lenguaje técnico.
incompleta, con escaso
uso de lenguaje técnico.
adecuado. Es confuso o
ininteligible.
IE17. Elabora la presentación en
un video, que cuenta con un
audio claro y volumen
adecuado, sin ruidos
ambientales que interrumpan la
información expuesta.   
El video elaborado para la
presentación cuenta con un
audio completamente claro, con
volumen estable y sin
interferencias. Se comprende
todo el contenido con facilidad.
El video elaborado para
la presentación cuenta
con un audio
mayormente claro,
aunque con leves
variaciones en el
volumen o sonido
ambiente ocasional. No
afecta
significativamente la
comprensión.
El video elaborado para
la presentación cuenta
con un audio que tiene
interferencias leves o
cambios de volumen
que dificultan en parte
la comprensión del
contenido.
El video elaborado para
la presentación cuenta
con un audio que tiene
ruidos o problemas
frecuentes que
dificultan entender el
mensaje.
El audio del video
elaborado para la
presentación es
ininteligible o no se
escucha.
2%
Total
Subdirección de Diseño Instruccional
2025
100%
8 