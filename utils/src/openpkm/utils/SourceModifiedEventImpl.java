/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.utils;

import openpkm.base.Source;
import openpkm.base.SourceFactory;
import openpkm.base.SourceModifiedEvent;
import openpkm.base.SourceProvider;

/**
 *
 * @author Rok Koren
 */
public class SourceModifiedEventImpl implements SourceModifiedEvent
{
    private final SourceProvider provider;
    private final Source oldSource;   
    private final Source newSource;
    
    public SourceModifiedEventImpl(SourceProvider provider, Source oldSource, Source newSource) 
    {
        this.provider = provider;
        this.oldSource = oldSource;
        this.newSource = newSource;
    }        
    
    @Override
    public SourceProvider getProvider() 
    {
        return provider;
    }

    @Override
    public Source getOldSource() 
    {
        return oldSource;
    } 
    
    @Override
    public Source getNewSource() 
    {
        return newSource;
    }     

    @Override
    public boolean isDataGroup(SourceFactory.DataGroup group) 
    {
        if(provider.getFactory().getDataGroup(oldSource) == group || provider.getFactory().getDataGroup(newSource) == group)
        {
            return true;
        }
        return false;
    }      
}
