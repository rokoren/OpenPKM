/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/NetBeansModuleDevelopment-files/moduleInstall.java to edit this template
 */
package openpkm.javafx;

import atlantafx.base.theme.Dracula;
import atlantafx.base.theme.NordDark;
import atlantafx.base.theme.NordLight;
import javafx.application.Application;
import javafx.application.Platform;
import org.openide.modules.ModuleInstall;

public class Installer extends ModuleInstall 
{
    @Override
    public void restored() 
    {
        Platform.setImplicitExit(false);
        /*
        System.setProperty("atlantafx", "true");
        Application.setUserAgentStylesheet(new Dracula().getUserAgentStylesheet());
        */
    }
}
