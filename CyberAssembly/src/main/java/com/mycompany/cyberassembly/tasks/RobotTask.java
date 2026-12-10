/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cyberassembly.tasks;

import com.mycompany.cyberassembly.model.CentralSoldadura;
import com.mycompany.cyberassembly.model.CintaTransportadora;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Clase que gestiona la lógica de los robots
 * 
 * @author Ekaterina Morozova
 */
public class RobotTask implements Runnable{
    private String nombre;
    private CintaTransportadora cinta;
    CentralSoldadura centralSoldadura;
    int numBateriasAProcesar; 
    
    public RobotTask(
            String nombre,
            CintaTransportadora cinta,
            CentralSoldadura centralSoldadura,
            int numBateriasAProcesar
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
      if(numBateriasAProcesar < 0){
          throw new IllegalArgumentException(
                  "El número de baterías no puede ser negativo"
          );
      } 
      this.nombre = nombre;
      this.cinta = cinta;
      this.centralSoldadura = centralSoldadura;
      this.numBateriasAProcesar = numBateriasAProcesar;
    }
    
    @Override
    public void run(){
        try{
            for(int i = 1; i <= numBateriasAProcesar; i++){
                if(Thread.currentThread().isInterrupted()){
                    break;
                }
                // Recoge una batería de la cinta o espera si está vacía
                cinta.agafarBateria();
                // Solicita y ocupa una estación de soldadura
                centralSoldadura.iniciarSoldadura(nombre);
                try{
                    int tiempoSoldaduraMs = ThreadLocalRandom
                            .current()
                            .nextInt(400, 900);
                    System.out.println(
                            "[ROBOT] - " +nombre+ " soldando batería " +i+ "/" +
                                    numBateriasAProcesar + 
                                    " (" +tiempoSoldaduraMs+ " ms)"
                    );
                    Thread.sleep(tiempoSoldaduraMs);
                }finally{
                    // Libera la estación al terminar o si se interrumpe
                   centralSoldadura.finalizarSoldadura(nombre);
                }
        }
        System.out.println("[ROBOT] - " + nombre + " finalizó su turno");
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
            System.out.println("[ROBOT] - " + nombre + " interrumpido");
        }
               
    }
    
}
