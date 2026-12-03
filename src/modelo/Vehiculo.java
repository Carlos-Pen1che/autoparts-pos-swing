package modelo;

import java.io.Serializable;

/**
 * Vehículo del cliente: marca, modelo y año.
 * Se usa para saber si una refacción le queda al carro.
 */
public class Vehiculo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String marca;
    private String modelo;
    private int anio;

    public Vehiculo(String marca, String modelo, int anio) {
        setMarca(marca);
        setModelo(modelo);
        setAnio(anio);
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new DatoInvalidoException("La marca no puede estar vacía");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new DatoInvalidoException("El modelo no puede estar vacío");
        }
        this.modelo = modelo.trim();
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        if (anio < 1980 || anio > 2026) {
            throw new DatoInvalidoException("El año debe estar entre 1980 y 2026");
        }
        this.anio = anio;
    }

    /**
     * Dice si este vehículo es el mismo que otro (misma marca, modelo y año).
     * No importa si se escribió con mayúsculas o minúsculas.
     */
    public boolean esIgualA(Vehiculo otro) {
        if (otro == null) {
            return false;
        }
        return marca.equalsIgnoreCase(otro.getMarca())
                && modelo.equalsIgnoreCase(otro.getModelo())
                && anio == otro.getAnio();
    }

    @Override
    public String toString() {
        return marca + " " + modelo + " " + anio;
    }
}
