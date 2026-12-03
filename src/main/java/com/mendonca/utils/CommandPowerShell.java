package com.mendonca.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;

public class CommandPowerShell {
    private Process powerShellProcess ;

    private HashMap<String,String> commands;

    public CommandPowerShell(){
        this.commands = new HashMap<>();
        this.commands.put("openFolder","powershell.exe Invoke-Item -LiteralPath '?' ");
        this.commands.put("openFile","powershell.exe cmd.exe /c '?' ");
    }

    public void runCommand(String command, String parameter ){

        String fullCommand = this.commands.get(command).replace("?",parameter);
        try{
            this.powerShellProcess = Runtime.getRuntime().exec(fullCommand);
            this.powerShellProcess.getOutputStream().close();
            BufferedReader reader = new BufferedReader(new InputStreamReader(this.powerShellProcess.getInputStream()));

            for(String line=reader.readLine(); line != null ; line = reader.readLine()  ){

                System.out.println(line);
            }
            reader.close();
        }catch (IOException exception){
            System.out.println(exception.getCause().getMessage());
        }

    }

}
