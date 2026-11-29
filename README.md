# DS.4E1--Ejercicio-6-Panel-de-Cotizaciones-Burs-tiles-en-Tiempo-Real

##  Explicacion y Razonamiento de la Solucion

Para resolver este ejercicio de cotizaciones bursatiles en tiempo real, aplique el patron Observer combinando el calculo dinamico de variacion porcentual con una coleccion segura para entornos multihilo.

El razonamiento de la solucion fue el siguiente:

* La interfaz (ObservadorCotizacion): Define el contrato comun mediante el metodo actualizar, recibiendo el simbolo del activo, su precio actual y el porcentaje de variacion respecto al valor anterior.
* La interfaz (SujetoAccion): Declara las operaciones para registrar, desvincular y notificar observadores.
* El Sujeto Concreto (AccionBursatil): Contiene el simbolo del activo y su precio. Para garantizar la seguridad ante modificaciones concurrentes de suscriptores durante el envio de notificaciones, utiliza una lista CopyOnWriteArrayList. Al cambiar el precio mediante el metodo actualizarPrecio, calcula la variacion porcentual respecto al precio previo y notifica a todos los paneles suscritos.
* Los Observadores Concretos (GraficoLineas, TablaResumen y AlertaVolatilidad): Implementan la interfaz para procesar los datos recibidos y redibujar sus componentes sin realizar consultas innecesarias ni sobrecargar la memoria.

De este modo se logra una propagacion eficiente de eventos financieros desacoplando el activo de los paneles visuales.

<img width="890" height="702" alt="image" src="https://github.com/user-attachments/assets/cbde57f6-e6aa-4718-a7c0-e8839ae351a9" />
