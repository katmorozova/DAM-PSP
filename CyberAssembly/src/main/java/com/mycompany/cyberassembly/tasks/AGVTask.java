/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cyberassembly.tasks;

import com.mycompany.cyberassembly.model.CintaTransportadora;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Clase que gestiona transporte
 * 
 * @author Ekaterina Morozova
 */
public class AGVTask implements Runnable{
    private String nombre;
    private CintaTransportadora cinta;
    private int numBateriasAEnviar;
    
    public AGVTask(
            String nombre,
            CintaTransportadora cinta,
            int numBateriasAEnviar
    ){
        if (cinta == null) {
            throw new IllegalArgumentException(
                    "La cinta transportadora no puede ser nula"
            );
        }
        if (numBateriasAEnviar < 0) {
            throw new IllegalArgumentException(
                    "El número de baterías no puede ser negativo"
            );
        }
        this.nombre = nombre;
        this.cinta = cinta;
        this.numBateriasAEnviar = numBateriasAEnviar;
    }

    @Override
    public void run() {
        try{
            for(int i = 1; i <= numBateriasAEnviar; i++){
                if(Thread.currentThread().isInterrupted()){
                    break;
                }
                int tiempoTransporteMs = ThreadLocalRandom
                        .current()
                        .nextInt(300, 800)
                ;
                System.out.println(
                        "[AGV] - " + nombre +
                            " transportando batería " + i +
                            "/" + numBateriasAEnviar +
                            " (" + tiempoTransporteMs + " ms)"
                );
                Thread.sleep(tiempoTransporteMs);
                cinta.colocarBateria();
            }
            System.out.println("[AGV] - " + nombre + " finalizó su turno");
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
            System.out.println("[AGV] - " + nombre + " interrumpido");
        }
    }
    
}
