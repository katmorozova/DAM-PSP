/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.cyberassembly.app;

import com.mycompany.cyberassembly.model.CentralSoldadura;
import com.mycompany.cyberassembly.model.CintaTransportadora;
import com.mycompany.cyberassembly.model.SupervisorCentral;
import com.mycompany.cyberassembly.tasks.AGVTask;
import com.mycompany.cyberassembly.tasks.RobotTask;
import com.mycompany.cyberassembly.tasks.SensorAvariesTask;
import com.mycompany.cyberassembly.tasks.TecnicMantenimentTask;
import com.mycompany.cyberassembly.view.DashboardTask;
import java.util.List;

/**
 * Clase principal de la simulación CyberAssembly que coordina los hilos de
 * AGVs, robots de ensamblaje, supervisor y dashboard, gestionando su inicio,
 * alertas y cierre
 * 
 * @author Ekaterina Morozova
 */
public class CyberAssembly {

    public static void main(String[] args) {
        
        CentralSoldadura central = new CentralSoldadura(2);
        CintaTransportadora cinta = new CintaTransportadora(4);
        SupervisorCentral supervisor = new SupervisorCentral();
        
        //Tareas de AGV
        Thread agv1 = new Thread(new AGVTask("AGV-1", cinta, 6), "AGV-1");
        Thread agv2 = new Thread(new AGVTask("AGV-2", cinta, 6), "AGV-2");
    
        //Tareas de Robots
        Thread robot1 = new Thread(
                new RobotTask("Robot-1", cinta, central, supervisor, 4), 
                "Robot-1"
        );
        Thread robot2 = new Thread(
                new RobotTask("Robot-2", cinta, central,supervisor, 4), 
                "Robot-2"
        );
        Thread robot3 = new Thread(
                new RobotTask("Robot-3", cinta, central,supervisor, 4), 
                "Robot-3"
        );
        
        List<Thread> robots = List.of(robot1, robot2, robot3);
        
        //Técnico de mantenimiento
        Thread tecnicoManteniment = new Thread(
                new TecnicMantenimentTask("Tecnico-1",central),"Tecnico-1"
        );
    
        //Dashboard
        Thread dashboard = new Thread(
                new DashboardTask(cinta, central, 700, robots), 
                "Dashboard"
        );
        
        //Sensor de averías como hilo de demonio
        Thread sensorThread = new Thread(
                new SensorAvariesTask("Sensor-1", central, 1500, 3000)
        );
        sensorThread.setDaemon(true);
        
        //Aquí arrancamos los hilos de trabajo y supervisión
        sensorThread.start();
        tecnicoManteniment.start();
        agv1.start();
        agv2.start();
        robot1.start();
        robot2.start();
        robot3.start();
        dashboard.start();
        
        try{
            //Simulamos alerta de sobrecalentamiento
            Thread.sleep(1000);
            supervisor.activarAlerta(true);
            
            Thread.sleep(1200);
            supervisor.activarAlerta(false);
            
            //Esperamos que AGV y Robots terminen su trabajo
            agv1.join();
            agv2.join();
            robot1.join();
            robot2.join();
            robot3.join();
            
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
            System.out.print("Hilo principal interrumpido: " + e.getMessage());
        } finally {
            // Detenemos tareas continuas al finalizar la producción
            tecnicoManteniment.interrupt();
            dashboard.interrupt();
            
            try{
                tecnicoManteniment.join();
                dashboard.join();
            } catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
        }
        System.out.println("-----RESUMEN FINAL-----");
        System.out.println(
                "Baterías restantes en cinta: " + 
                        cinta.getBateriesActuals() + "/" + 
                        cinta.getCapacitat()
        );
        System.out.println(
                "Estaciones disponibles: " + central.getEstacionesDisponibles()
        );
        System.out.println(
                "Estaciones averiadas: " + central.getEstacionesAveriadas()
        );
        System.out.println(
                "Soldaduras completadas: " + central.getSoldadurasCompletadas()
        );
    }
}
