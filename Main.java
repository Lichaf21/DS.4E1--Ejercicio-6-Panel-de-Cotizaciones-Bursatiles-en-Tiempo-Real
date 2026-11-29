import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// 1. Interfaz del Observador
interface ObservadorCotizacion {
    void actualizar(String simbolo, double precioActual, double variacionPorcentual);
}

// 2. Interfaz del Sujeto
interface SujetoAccion {
    void registrarObservador(ObservadorCotizacion o);
    void desvincularObservador(ObservadorCotizacion o);
    void notificarObservadores();
}

// 3. Sujeto Concreto con coleccion segura para concurrencia
class AccionBursatil implements SujetoAccion {
    private String simbolo;
    private double precioActual;
    private double variacionPorcentual;
    // CopyOnWriteArrayList permite iteraciones seguras ante cambios en caliente
    private List<ObservadorCotizacion> observadores;

    public AccionBursatil(String simbolo, double precioInicial) {
        this.simbolo = simbolo;
        this.precioActual = precioInicial;
        this.variacionPorcentual = 0.0;
        this.observadores = new CopyOnWriteArrayList<>();
    }

    public String getSimbolo() {
        return simbolo;
    }

    public double getPrecioActual() {
        return precioActual;
    }

    @Override
    public void registrarObservador(ObservadorCotizacion o) {
        observadores.add(o);
        System.out.println("[SISTEMA] Panel financiero suscrito a la accion: " + simbolo);
    }

    @Override
    public void desvincularObservador(ObservadorCotizacion o) {
        observadores.remove(o);
        System.out.println("[SISTEMA] Panel financiero desvinculado de la accion: " + simbolo);
    }

    @Override
    public void notificarObservadores() {
        for (ObservadorCotizacion o : observadores) {
            o.actualizar(simbolo, precioActual, variacionPorcentual);
        }
    }

    // Actualizacion de precio y calculo de variacion porcentual
    public void actualizarPrecio(double nuevoPrecio) {
        if (precioActual > 0) {
            this.variacionPorcentual = ((nuevoPrecio - precioActual) / precioActual) * 100.0;
        } else {
            this.variacionPorcentual = 0.0;
        }
        this.precioActual = nuevoPrecio;
        System.out.printf("\n[MERCADO BURSATIL] %s -> Nuevo Precio: $%.2f (Variacion: %.2f%%)\n", simbolo, precioActual, variacionPorcentual);
        notificarObservadores();
    }
}

// 4. Observadores Concretos
class GraficoLineas implements ObservadorCotizacion {
    @Override
    public void actualizar(String simbolo, double precioActual, double variacionPorcentual) {
        System.out.printf("[GRAFICO LINEAS - %s] Dibujando nuevo punto en historia: $%.2f\n", simbolo, precioActual);
    }
}

class TablaResumen implements ObservadorCotizacion {
    @Override
    public void actualizar(String simbolo, double precioActual, double variacionPorcentual) {
        String tendencia = variacionPorcentual >= 0 ? "+" : "";
        System.out.printf("[TABLA RESUMEN - %s] Fila actualizada -> Precio: $%.2f | Cambio: %s%.2f%%\n", simbolo, precioActual, tendencia, variacionPorcentual);
    }
}

class AlertaVolatilidad implements ObservadorCotizacion {
    private double umbralAlerta;

    public AlertaVolatilidad(double umbralAlerta) {
        this.umbralAlerta = umbralAlerta;
    }

    @Override
    public void actualizar(String simbolo, double precioActual, double variacionPorcentual) {
        if (Math.abs(variacionPorcentual) >= umbralAlerta) {
            System.out.printf("[ALERTA VOLATILIDAD - %s] ATENCION: Movimiento brusco detectado! Variacion de %.2f%%\n", simbolo, variacionPorcentual);
        }
    }
}

// 5. Clase Principal Ejecutable
public class Main {
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   PANEL DE COTIZACIONES BURSATILES - OBSERVER    ");
        System.out.println("==================================================\n");

        AccionBursatil accionApple = new AccionBursatil("AAPL", 150.0);

        ObservadorCotizacion grafico = new GraficoLineas();
        ObservadorCotizacion tabla = new TablaResumen();
        ObservadorCotizacion alerta = new AlertaVolatilidad(2.0); // Alerta si varia 2% o mas

        System.out.println("--- Suscribiendo paneles financieros ---");
        accionApple.registrarObservador(grafico);
        accionApple.registrarObservador(tabla);
        accionApple.registrarObservador(alerta);

        // Movimiento 1: Subida leve (+1.33%)
        accionApple.actualizarPrecio(152.0);

        // Movimiento 2: Caida fuerte (-3.29%) -> Dispara alerta de volatilidad
        accionApple.actualizarPrecio(147.0);

        // Desvincular grafico y simular otro movimiento
        System.out.println("\n--- Desvinculando Grafico de Lineas ---");
        accionApple.desvincularObservador(grafico);

        // Movimiento 3: Subida fuerte (+3.40%)
        accionApple.actualizarPrecio(152.0);
    }
}