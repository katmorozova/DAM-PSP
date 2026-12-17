/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cyberassembly.model;

import java.util.concurrent.Semaphore;

/**
 * Clase que gestiona el estado de un conjunto de estaciones de
 * soldadura (libres, ocupadas o averiadas), coordina la espera de robots y
 * mantenimiento y controla el acceso al registro de calidad mediante un semáforo
 * 
 * @author Ekaterina Morozova
 */
public class CentralSoldaduraAvaries {
    
    //Estados posibles de cada estación de soldadura
    public enum EstatEstacio {
        LLIURE, OCUPADA, AVERIADA
    }
    
    private int numEstacions;
    private EstatEstacio[] estats;
    private Semaphore semRegistre = new Semaphore(1, true);

    public CentralSoldaduraAvaries(int numEstacions){
        this.numEstacions = numEstacions;
        this.estats = new EstatEstacio[numEstacions];
        
        for(int i = 0; i < numEstacions; i++){
            estats[i] = EstatEstacio.LLIURE;
        }
    }

    //Método que devuelve estación libre
    public synchronized int adquirirEstacio(String idRobot) 
            throws InterruptedException {
        int estacioLliure;
        while((estacioLliure = buscarEstacioLliure()) == -1){
            wait();
        }
        estats[estacioLliure] = EstatEstacio.OCUPADA;
        return estacioLliure;
        
    }
    
    //Método que libera la estación ocupada
    public synchronized void liberarEstacio(int idEstacio){
        if(idEstacio >= 0 && idEstacio < numEstacions){
            if(estats[idEstacio] == EstatEstacio.OCUPADA){
                estats[idEstacio] = EstatEstacio.LLIURE;
            }
            notifyAll();
        }
    }
    
    //Método que simula una avería
    public synchronized boolean simularAveria(int idEstacio){
        if(
                idEstacio >= 0 && idEstacio < numEstacions && 
                estats[idEstacio] == EstatEstacio.LLIURE
        ){
            estats[idEstacio] = EstatEstacio.AVERIADA;
            System.out.println(
                    "[SENSOR-AVERÍES] - Avería en la central #" +
                            idEstacio+ "Necesita reparación"
            );
            notifyAll();
            return true;
        }
       return false;
    }
    
    //Método que espera una estación averiada
    public synchronized int esperarEstacioAvariada() throws InterruptedException {
        int idEstacioAvariada;
        while((idEstacioAvariada = buscarEstacioAvariada()) == -1){
            wait();
        }
        return idEstacioAvariada;
    }
    
    //Método que repara las estaciones averiadas
    public synchronized void finalitzarReparacio(int idEstacio){
        if (
                idEstacio >= 0 && idEstacio < numEstacions && 
                estats[idEstacio] == EstatEstacio.AVERIADA
        ) {
            estats[idEstacio] = EstatEstacio.LLIURE;
            System.out.println(
                "[MANTENIMENT] - Estación #" +idEstacio+ " ha sido REPARADA"
            );
            notifyAll();
        }
    }
    
   //Método que devuelve estación libre 
    private int buscarEstacioLliure(){
        for(int i = 0; i < numEstacions; i++){
            if(estats[i] == EstatEstacio.LLIURE){
                return i;
            }
        }
        return -1;
    }
    
    //Método que busca la primera estación averiada
    private int buscarEstacioAvariada() {
        for(int i = 0; i < numEstacions; i++){
            if(estats[i] == EstatEstacio.AVERIADA){
                return i;
            }
        }
        return -1;
    }
    
    //Método que devuelve el número total de estaciones gestionadas
    public int getNumEstacions(){
        return numEstacions;
    }
    
    //Método que registra la firma del certificado de calidad
    public void signarRegistre(String nombreRobot) throws InterruptedException {
        semRegistre.acquire();
        try{
            System.out.println(
                    "[REGISTRE] - " + nombreRobot + 
                            " se firma el certificado de calidad"
            );
            Thread.sleep(100);
        } finally {
            semRegistre.release();
        }
    }
    
}
