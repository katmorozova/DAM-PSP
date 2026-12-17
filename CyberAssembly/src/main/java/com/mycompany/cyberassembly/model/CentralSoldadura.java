/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cyberassembly.model;

import java.util.concurrent.Semaphore;

/**
 * Clase que gestiona los estaciones y los registros
 * 
 * @author Ekaterina Morozova
 */
public class CentralSoldadura {
    
    public enum EstadoEstacion {
        LIBRE, OCUPADA, AVERIADA
    }

    private final int numEstaciones;
    private final EstadoEstacion[] estados;
    private final Semaphore estacionesDisponibles;
    private final Semaphore registroCentral = new Semaphore(1, true);
    private int soldadurasCompletadas = 0;
    
    public CentralSoldadura(int numEstaciones){
        if(numEstaciones <= 0){
            throw new IllegalArgumentException(
                    "El número de estaciones debe ser mayor que 0"
            );
        }
        this.numEstaciones = numEstaciones;
        this.estados = new EstadoEstacion[numEstaciones];
        for(int i = 0; i < numEstaciones; i++){
            this.estados[i] = EstadoEstacion.LIBRE;
        }
        this.estacionesDisponibles = new Semaphore(numEstaciones, true);
    }
    
    //Método para iniciar trabajo en centro de la soldadura
    public int iniciarSoldadura(String robotName) throws InterruptedException {
        estacionesDisponibles.acquire();
        synchronized (this) {
            int index = buscarEstacionPorEstado(EstadoEstacion.LIBRE);
            if (index == -1) {
                estacionesDisponibles.release();
                throw new IllegalStateException(
                        "No se encontró estación LIBRE tras adquirir permiso"
                );
            }
            estados[index] = EstadoEstacion.OCUPADA;

        System.out.println(
                "[SOLDADURA] - " + robotName + 
                " ocupó la estación #" + index
        );
        return index;
        }
    }
    
    //Método que finaliza el trabajo en el centro de la soldadura
    public void finalizarSoldadura(String robotName, int idEstacion){
        synchronized(this) {
            if (
                    idEstacion >= 0 && idEstacion < numEstaciones && 
                    estados[idEstacion] == EstadoEstacion.OCUPADA
            ) {
                estados[idEstacion] = EstadoEstacion.LIBRE;
            }
            soldadurasCompletadas++;
            System.out.println(
                    "[SOLDADURA] - " + robotName + 
                    " liberó la estación #" +idEstacion+ ". Total completadas: " + 
                    soldadurasCompletadas
            );
            notifyAll();
        }
        estacionesDisponibles.release();
    }
    
    //Método para firmar el certificado de registro
    public void firmarRegistro(String robotName)throws InterruptedException {
        registroCentral.acquire();
        try{
            System.out.println(
                    "[REGISTRO] - " +robotName+ 
                            " está firmando el certificado de registro"
            );
            Thread.sleep(100);
        } finally {
            registroCentral.release();
        }
    }
    
    //Método que simula una avería
    public boolean simularAveria(String origen) {
        if (!estacionesDisponibles.tryAcquire()) {
            return false;
        }
        synchronized (this) {
            int index = buscarEstacionPorEstado(EstadoEstacion.LIBRE);
            if (index != -1) {
                estados[index] = EstadoEstacion.AVERIADA;
                System.out.println(
                        "[" + origen + "] - ¡Avería detectada en la estación #" +
                        index + "! Queda fuera de servicio hasta su reparación"
                );
                notifyAll();
                return true;
            } else {
                estacionesDisponibles.release();
                return false;
            }
        }
    }

    
    //Método que devuelve las soldaduras completadas
    public synchronized int getSoldadurasCompletadas(){
        return soldadurasCompletadas;
    }
    
    // Método para consultar cuántas estaciones están libres en este momento
    public int getEstacionesDisponibles() {
        return estacionesDisponibles.availablePermits();
    }
    
    //Método para consultar número de estaciones pendientes de reparación
    public synchronized int getEstacionesAveriadas(){
        int count = 0;
        for (EstadoEstacion estado : estados) {
            if (estado == EstadoEstacion.AVERIADA){
                count++;
            }
        }
        return count;

    }
    
    //Método para consultar cuántas estaciones están ocupadas
    public synchronized int getEstacionesOcupadas() {
        int count = 0;
        for (EstadoEstacion estado : estados) {
            if (estado == EstadoEstacion.OCUPADA){
                count++;
            }
        }
        return count;
    }

    
    // Método para esperar hasta que exista una estación averiada
    public synchronized int esperarEstacionAvariada() throws InterruptedException {
        while (buscarEstacionPorEstado(EstadoEstacion.AVERIADA) == -1) {
            wait();
        }
        return buscarEstacionPorEstado(EstadoEstacion.AVERIADA);
    }

    
    //Método para reparar y reactivar una estación averiada
    public void finalizarReparacion(int idEstacion) {
        boolean reparada = false;
        synchronized (this) {
            if (
                    idEstacion >= 0 && idEstacion < numEstaciones && 
                    estados[idEstacion] == EstadoEstacion.AVERIADA
            ) {
                estados[idEstacion] = EstadoEstacion.LIBRE;
                reparada = true;
                System.out.println(
                        "[MANTENIMIENTO] - Estación #" + idEstacion + 
                                " REPARADA y reactivada"
                );
                notifyAll();
            }
        }
        if (reparada) {
            estacionesDisponibles.release();
        }
    }

    //Método que busca una estación según su estado
    private int buscarEstacionPorEstado(EstadoEstacion estadoBuscado) {
        for (int i = 0; i < numEstaciones; i++) {
            if (estados[i] == estadoBuscado) {
                return i;
            }
        }
        return -1;
    }
    
    public int getNumEstaciones() {
        return numEstaciones;
    }

}
