/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.echo.clientserver.sayhello.server;

import com.echo.clientserver.sayhello.SayHello; 
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 *
 * @author risky
 */


public class SayHelloServer extends UnicastRemoteObject implements SayHello {
    
    public SayHelloServer() throws RemoteException {
        super(); 
    }

    @Override
    public String sayHello(String nama) throws RemoteException {

        System.out.println("Server: Menerima panggilan untuk " + nama);
        return "Halo, " + nama + "! Respons dari Server RMI.";
    }
    
}