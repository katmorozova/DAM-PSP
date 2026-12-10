/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cyberassembly.model;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Clase que gestiona la cinta transportadora
 * 
 * @author Ekaterina Morozova
 */
public class CintaTransportadora {
    
    private final int capacitat;
    private int bateriesActuals = 0;
    
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition cintaNoPlena = lock.newCondition();
    private final Condition cintaNoBuida = lock.newCondition();
    
    public CintaTransportadora(int capacitat){
        this.capacitat = capacitat;
    }
    
    // Devuelve cantidad de baterías que hay en este momento en la cinta
    public int getBateriesActuals() {
        lock.lock();
        try {
            return bateriesActuals;
        } finally {
            lock.unlock();
        }
    }

    // Devuelve la capacidad máxima de la cinta
    public int getCapacitat() {
        return capacitat;
    }
    
    //Método para que los AGV coloquen batería
    public void colocarBateria() throws InterruptedException {
        lock.lock();
        try{
            while(bateriesActuals >= capacitat){
                //Esperamos si la cinta esta llena
                cintaNoPlena.await();
            }
            bateriesActuals++;
            System.out.println(
                    "[AGV] - Batería colocada. Total en cinta: " 
                            + bateriesActuals
            );
            //Avisamos los robots
            cintaNoBuida.signalAll();
        }finally {
            lock.unlock();
        }
    }    
    
    
    //Método para que los Robots recojan una bateria
    public void agafarBateria() throws InterruptedException{
        lock.lock();
        try{
            while(bateriesActuals <= 0){
                cintaNoBuida.await();
            }
            bateriesActuals--;
            System.out.println(
                    "[ROBOT] - Batería recogida. Total en cinta: " + 
                    bateriesActuals
            );
            //Avisamos los AGV
            cintaNoPlena.signalAll();
        } finally {
            lock.unlock();
        }
    }
    
}
