Caso de estudio 01

RecetaYa
RecetaYa es una cadena de farmacias que busca digitalizar la gestión de recetas médicas.
El médico emite una receta desde una aplicación, indicando el paciente, los medicamentos y la sucursal donde serán dispensados. Posteriormente, el farmacéutico consulta las recetas que tienen stock reservado y realiza la dispensación.

Problemática
Durante períodos de alta demanda se pueden emitir muchas recetas simultáneamente. Si la reserva de stock se realiza directamente durante la emisión de cada receta, el sistema puede presentar demoras o fallar si el servicio de inventario no está disponible temporalmente.
Por este motivo, la emisión de la receta y la reserva del stock deben ser procesos independientes.
Cuando el médico confirma una receta, esta debe registrarse inmediatamente como aceptada y pendiente de reserva. La reserva del stock deberá realizarse posteriormente de forma asíncrona, sin bloquear al médico.

Requerimientos
El sistema debe permitir:
•	Autenticación y autorización según el rol del usuario.
•	Al médico, emitir recetas indicando paciente, medicamentos y sucursal.
•	Al farmacéutico, consultar recetas con stock reservado y realizar su dispensación.
•	Gestionar un catálogo de medicamentos y el stock disponible por sucursal.
•	Actualizar el inventario al realizar una dispensación.
El acceso a los servicios deberá realizarse mediante Amazon API Gateway, sin exponer directamente los microservicios.

Arquitectura serverless
El proceso de reserva de stock deberá implementarse utilizando:
•	Amazon SQS: para encolar las solicitudes de reserva.
•	AWS Lambda: para procesar las solicitudes de manera asíncrona.
•	Microservicio de Inventario: para verificar y reservar el stock.
Si el inventario no está disponible temporalmente, la solicitud deberá permanecer en la cola para ser procesada posteriormente.

Microservicios
El sistema estará compuesto por los siguientes microservicios:
1.	Autenticación y usuarios
2.	Recetas
3.	Inventario
4.	Dispensación

Roles
•	Médico: emite recetas.
•	Farmacéutico: consulta recetas reservadas y realiza la dispensación.
