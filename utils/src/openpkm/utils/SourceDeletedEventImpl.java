/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.utils;

import openpkm.base.Source;
import openpkm.base.SourceDeletedEvent;
import openpkm.base.SourceFactory;
import openpkm.base.SourceProvider;

/**
 *
 * @author Rok Koren
 */
public class SourceDeletedEventImpl implements SourceDeletedEvent
{
    private final SourceProvider provider;
    private final Source source;   
    
    public SourceDeletedEventImpl(SourceProvider provider, Source source) 
    {
        this.provider = provider;
        this.source = source;
    }        
    
    @Override
    public SourceProvider getProvider() 
    {
        return provider;
    }

    @Override
    public Source getSource() 
    {
        return source;
    }    

    @Override
    public boolean isDataGroup(SourceFactory.DataGroup group) 
    {
        if(provider.getFactory().getDataGroup(source) == group)
        {
            return true;
        }
        return false;
    }    
}
