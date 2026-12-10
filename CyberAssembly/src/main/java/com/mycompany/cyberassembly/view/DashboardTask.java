/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cyberassembly.view;

import com.mycompany.cyberassembly.model.CentralSoldadura;
import com.mycompany.cyberassembly.model.CintaTransportadora;

/**
 * Clase que muestra la información por la consola
 * 
 * @author Ekaterina Morozova
 */
public class DashboardTask implements Runnable{
    
        private CintaTransportadora cinta;
        private CentralSoldadura centralSoldadura;
        private long intervaloMs;
        
        public DashboardTask(
                CintaTransportadora cinta,
                CentralSoldadura centralSoldadura,
                long intervaloMs
        ){
        if(cinta == null){
            throw new IllegalArgumentException(
                    "La cinta transportadora no puede ser nula"
            );
        }
        if(centralSoldadura == null){
            throw new IllegalArgumentException(
                  "La central de soldadura no puede ser nula"
            );
        } 
        if(intervaloMs < 0){
            throw new IllegalArgumentException(
                  "El intervalo de refresco debe ser mayor que o ms"
            );
        } 
        this.cinta = cinta;
        this.centralSoldadura = centralSoldadura;
        this.intervaloMs = intervaloMs;
        }

    @Override
    public void run() {
        try{
            while(!Thread.currentThread().isInterrupted()){
                imprimirEstado();
                // Pausa el hilo hasta el siguiente refresco
                Thread.sleep(intervaloMs);
            }
        }catch(InterruptedException e){
            // Restaura la marca de interrupción del hilo si se interrumpe durante Thread.sleep
            Thread.currentThread().interrupt();
        }finally{
            imprimirEstado();
            System.out.println("[DASHBOARD] - Monitor detenido");
        }
        
    }
    
    // Método que imprime por consola los datos actuales de la cinta y la soldadura
    private void imprimirEstado(){
        int enCinta = cinta.getBateriesActuals();
        int capacidad = cinta.getCapacitat();
        int soldaduras = centralSoldadura.getSoldadurasCompletadas();
        
        System.out.println(
                "-----[DASHBOARD]----- \nCinta: " + enCinta + "/" + capacidad
                + "\nSoldaduras completadas: " + soldaduras
        );
    
    }
    
    
}
    

