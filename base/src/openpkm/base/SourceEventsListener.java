/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.util.EventListener;

/**
 *
 * @author Rok Koren
 */
public interface SourceEventsListener extends EventListener
{
    void sourceAdded(Source source);
    void sourceDeleted(Source source);
    void sourceModified(Source source);
}
