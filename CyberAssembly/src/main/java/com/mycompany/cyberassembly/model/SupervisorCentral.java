/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cyberassembly.model;

/**
 * Clase que controla averias y paradas
 * 
 * @author Ekaterina Morozova
 */
public class SupervisorCentral {
    private boolean alertaSobrecalentamiento = false;
    
    //Método sincronizado para activar o desactivar la alerta
    public synchronized void activarAlerta(boolean estat){
        this.alertaSobrecalentamiento = estat;
        if(!estat){
            notifyAll();
            System.out.println(
                    "\n[SUPERVISOR] - ALERTA RESUELTA. Reanudando la producción"
            );
        }else{
            System.out.println(
                    "\n[SUPERVISOR] - ALERTA DE SOBRECALENTAMIENTO ACTIVADA! "
                            + "Pausando robots"
            );
        }
    }
    
    //Método de comprobación para los robots
    public synchronized void comprobarAlerta() throws InterruptedException {
        while(alertaSobrecalentamiento){
            System.out.println(
                    Thread.currentThread().getName() + 
                    " pausado por alerta de temperatura"
            );
            wait();
        }
    }
    
}
