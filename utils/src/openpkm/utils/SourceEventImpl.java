package openpkm.utils;

import openpkm.base.Source;
import openpkm.base.SourceEvent;
import openpkm.base.SourceFactory;
import openpkm.base.SourceProvider;

/**
 *
 * @author Rok Koren
 */
public class SourceEventImpl implements SourceEvent
{
    private final SourceProvider provider;
    private final Source source;

    public SourceEventImpl(SourceProvider provider, Source source) 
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
