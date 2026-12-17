/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cyberassembly.tasks;

import com.mycompany.cyberassembly.model.CentralSoldadura;

/**
 * Clase que modela el turno de un técnico de mantenimiento: 
 * 
 * espera de forma bloqueante a que exista una estación averiada, 
 * simula su reparación y la devuelve al servicio hasta que el hilo es interrumpido
 * 
 * @author Ekaterina Morozova
 */
public class TecnicMantenimentTask implements Runnable{

    private final String nombre;
    private final CentralSoldadura central;
    
    
    public TecnicMantenimentTask(
            String nombre,
            CentralSoldadura central 
    ){
        if (central == null) {
            throw new IllegalArgumentException(
                    "La central de soldadura no puede ser nula"
            );
        }
        this.nombre = nombre;
        this.central = central;

    }
    
    @Override
    public void run() {
        try{
            while(!Thread.currentThread().isInterrupted()){
                //Esperamos hasta que una estación se cambia su estado a AVERIADA
                int idEstacio = central.esperarEstacionAvariada();
                System.out.println(
                        "[MANTENIMIENTO] - " + nombre + 
                                " ha empezado reparación de la estación #" +
                                idEstacio
                );
                Thread.sleep(700);
                // Marca la estación como reparada y notifica hilos en la espera
                central.finalizarReparacion(idEstacio);
            }
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
        } finally {
            System.out.println(
                    "[MANTENIMIENTO] - " +nombre+ " ha finalizado su turno"
            );
        }
    }
     
}
