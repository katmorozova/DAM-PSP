/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cyberassembly.tasks;

import com.mycompany.cyberassembly.model.CentralSoldadura;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Clase que gestiona sensores de averias
 * 
 * Opcional(opcion B)
 * 
 * @author Ekaterina Morozova
 */
public class SensorAvariesTask implements Runnable{
    private String nombreSensor;
    private CentralSoldadura centralSoldadura;
    private long minIntervaloMs;
    private long maxIntervaloMs;
    
    public SensorAvariesTask(
            String nombreSensor,
            CentralSoldadura centralSoldadura,
            long minIntervaloMs,
            long maxIntervaloMs
    ){
        if(centralSoldadura == null){
            throw new IllegalArgumentException(
                    "La central de soldadura no puede ser nula"
            );
        }
        if(minIntervaloMs < 0 || maxIntervaloMs < minIntervaloMs){
            throw new IllegalArgumentException(
                    "Intervalo de tiempo no válido para el sensor de averías"
            );
        }
        this.nombreSensor = nombreSensor;
        this.centralSoldadura = centralSoldadura;
        this.minIntervaloMs = minIntervaloMs;
        this.maxIntervaloMs = maxIntervaloMs;
    }
    @Override
    public void run(){
        try{
            //Repite mientras el hilo no haya sido marcado como interrumpido
            while(!Thread.currentThread().isInterrupted()){
                // Calcula un tiempo de espera aleatorio dentro del rango
                long esperaMs = ThreadLocalRandom.current()
                        .nextLong(minIntervaloMs, maxIntervaloMs + 1);
            Thread.sleep(esperaMs);
            
            if(Thread.currentThread().isInterrupted()){
                break;
            }
            //Comunica a la central de soldadura que se ha producido una avería
            centralSoldadura.reportarAveria(nombreSensor);
            }
        }catch(InterruptedException e){
            Thread.currentThread().isInterrupted();
        } finally {
            System.out.println(
                    "["+nombreSensor+"] - Sensor de averías detenido"
            );
        }
    }
    
}
