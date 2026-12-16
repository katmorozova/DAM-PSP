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
    
    private final Semaphore estacionesDisponibles;
    private final Semaphore registroCentral = new Semaphore(1, true);
    private int soldadurasCompletadas = 0;
    private int estacionesAveriadas = 0;
    
    public CentralSoldadura(int numEstaciones){
        if(numEstaciones <= 0){
            throw new IllegalArgumentException(
                    "El número de estaciones debe ser mayor que 0"
            );
        }
        this.estacionesDisponibles = new Semaphore(numEstaciones, true);
    }
    
    //Método para iniciar trabajo en centro de la soldadura
    public void iniciarSoldadura(String robotName) throws InterruptedException {
        estacionesDisponibles.acquire();
        System.out.println("[SOLDADURA] - " + robotName + " ocupó una estación");
    }
    
    //Método que finaliza el trabajo en el centro de la soldadura
    public void finalizarSoldadura(String robotName){
        synchronized(this) {
            soldadurasCompletadas++;
            System.out.println(
                    "[SOLDADURA] - " + robotName + 
                    " liberó una estación. Total completadas: " + 
                    soldadurasCompletadas
            );
        }
        estacionesDisponibles.release();
    }
    
    //Método para firmar el certificado de registro
    public void firmarRegistro(String robotName)throws InterruptedException {
        registroCentral.acquire();
        try{
            System.out.println(
                    "[REGISTRO] - " +robotName+ 
                            "está firmando el certificado de registro"
            );
            Thread.sleep(100);
        } finally {
            registroCentral.release();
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
        return estacionesAveriadas;
    }
    
    //Método para avisar sobre avería
    public void reportarAveria(String origen){
        if(estacionesDisponibles.tryAcquire()){
            synchronized(this){
                estacionesAveriadas++;
            }
            System.out.println(
                    "[" +origen+ "] - "
                            + "¡Se ha detectado un fallo de funcionamiento! "
                            + "La estación ha quedado inoperativa"
            );
        }else{
            System.out.println("[" +origen+ "] - "
                    + "Se ha detectado un fallo en la estación activa"
            );
        }
    }
    
    //Método para reparar y reactivar una estación averiada
    
}
