/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.neo4j;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.prefs.Preferences;
import openpkm.base.ChildrenDomain;
import openpkm.base.ChildrenGoal;
import openpkm.base.ChildrenGtdCollection;
import openpkm.base.ChildrenThought;
import openpkm.base.ChildrenTopic;
import openpkm.base.Domain;
import openpkm.base.Goal;
import openpkm.base.GtdCollection;
import openpkm.base.Thought;
import openpkm.base.Topic;
import openpkm.base.VisibilityProvider;
import org.neo4j.driver.Session;

/**
 *
 * @author Rok Koren
 */
public interface Neo4jInstance
{
    String PROP_NEO4J_TYPE     = "neo4j.type";     
    String PROP_NEO4J_URI      = "neo4j.uri";
    String PROP_NEO4J_USERNAME = "neo4j.username";   
    String PROP_NEO4J_PASSWORD = "neo4j.password";               
    String PROP_NEO4J_DATABASE = "neo4j.database";
    String PROP_INSTANCE_ID    = "instance.id";     
    String PROP_INSTANCE_NAME  = "instance.name";   
    
    String getInstanceID();
    String getNeo4jUri();
    void setNeo4jUri(String uri);
    String getNeo4jUsername();
    void setNeo4jUsername(String username);
    String getNeo4jPassword();
    void setNeo4jPassword(String password);    
    String getNeo4jDatabase();
    void setNeo4jDatabase(String database);        
    String getInstanceName();
    void setInstanceName(String name);
    Type getNeo4jType();
    void setNeo4jType(Type type);
    Preferences getPreferences();
    
    Session getSession();
    
    List<Domain> getRootDomains(String projectID);
    List<ChildrenDomain> getChildrenDomains(String parentID);
    Domain addRootDomain(String projectID, String name, String tag);
    Domain addRootDomain(String projectID, String domainID, String name, String tag);
    void removeRootDomain(String domainID);
    ChildrenDomain addChildrenDomain(String parentID, String name, String tag, VisibilityProvider.Modifier modifier);
    ChildrenDomain addChildrenDomain(String parentID, String domainID, String name, String tag, VisibilityProvider.Modifier modifier);
    void removeChildrenDomain(ChildrenDomain domain);  
    /*
    List<DomainChannel> getDomainChannels(String domainID);    
    DomainChannel addDomainChannel(String domainID, String name, Properties props, DomainChannel.Type type);
    DomainChannel addDomainChannel(String domainID, String channelID, String name, Properties props, DomainChannel.Type type);    
    */
    
    List<Topic> getRootTopics(String projectID);
    List<ChildrenTopic> getChildrenTopics(String parentID);
    Topic addRootTopic(String projectID, String name, String tag);
    Topic addRootTopic(String projectID, String topicID, String name, String tag);
    void removeRootTopic(String topicID);
    ChildrenTopic addChildrenTopic(String parentID, String name, String tag, VisibilityProvider.Modifier modifier);
    ChildrenTopic addChildrenTopic(String parentID, String topicID, String name, String tag, VisibilityProvider.Modifier modifier);
    void removeChildrenTopic(ChildrenTopic topic);
    
    List<GtdCollection> getRootCollections(String collectionID);
    List<ChildrenGtdCollection> getChildrenCollections(String parentID);
    GtdCollection addRootCollection(String projectID, String name, String tag, boolean calendar, String style);
    GtdCollection addRootCollection(String projectID, String topicID, String name, String tag, boolean calendar, String style);
    void removeRootCollection(String collectionID);
    ChildrenGtdCollection addChildrenCollection(String parentID, String name, String tag, VisibilityProvider.Modifier modifier);
    ChildrenGtdCollection addChildrenCollection(String parentID, String collectionID, String name, String tag, VisibilityProvider.Modifier modifier);
    void removeChildrenCollection(ChildrenGtdCollection collection);    
   
    /*
    List<Goal> getRootGoals(String projectID);    
    List<ChildrenGoal> getChildrenGoals(String parentID);    
    Goal addRootGoal(String topic, String name, String tag, Goal.Level level, LocalDate startDate, LocalDate endDate, String vision, String accountability, String rewards, String obstacles, String support, String brainstorming);    
    void removeRootGoal(String goalID);    
    ChildrenGoal addChildrenGoal(String parentID, String name, String tag, Goal.Level level, LocalDate startDate, LocalDate endDate, String vision, String accountability, String rewards, String obstacles, String support, String brainstorming, VisibilityProvider.Modifier modifier);    
    void removeChildrenGoal(ChildrenGoal goal);   
    */
    
    Goal getGoal(String goalID) throws NoSuchElementException;
    List<Goal> getRootGoals(String visibilityID);    
    List<ChildrenGoal> getChildrenGoals(String parentID);    
    Goal addRootGoal(Session session, String visibilityID, String name, String description, Goal.Level level, Goal.Priority priority, Set<String> tags) throws Exception;  
    ChildrenGoal addChildrenGoal(Session session, String visibilityID, Goal parent, String name, String description, Goal.Level level, Goal.Priority priority, Set<String> tags) throws Exception; 
    void goalHasTopic(Session session, Goal goal, Topic topic, VisibilityProvider.Modifier visibility) throws Exception;
    void goalHasParent(Session session, Goal goal, Goal parent, VisibilityProvider.Modifier visibility) throws Exception;  
    void removeGoal(Session session, String goalID) throws Exception;  
    String updateGoal(Session session, String goalID, boolean achived) throws Exception;
    
    Thought getThought(String thoughtID) throws NoSuchElementException;
    List<Thought> getRootThoughts(String projectID);    
    List<ChildrenThought> getChildrenThoughts(String parentID);    
    Thought addRootThought(Session session, String projectID, String text, Thought.Type type, Set<String> tags) throws Exception;  
    ChildrenThought addChildrenThought(Session session, String projectID, Thought parent, String text, Thought.Type type, Set<String> tags) throws Exception; 
    void thoughtHasTopic(Session session, Thought thought, Topic topic, VisibilityProvider.Modifier visibility) throws Exception;
    void thoughtHasParent(Session session, Thought thought, Thought parent, VisibilityProvider.Modifier visibility) throws Exception;  
    void removeThought(Session session, String thoughtID) throws Exception;       
    
    public enum Type 
    {
        NEO4J_DESKTOP("Neo4j Desktop"),
        AURADB_FREE("AuraDB Free"),
        AURADB_PROFESSIONAL("AuraDB Professional");

        private String string;

        Type(String string) 
        {
            this.string = string;
        }

        @Override
        public String toString() {
            return string;
        }
        
        public static Optional<Type> get(String string) {
            return Arrays.stream(Type.values())
                    .filter(level -> level.string.equalsIgnoreCase(string))
                    .findFirst();
        }     
    }      
    
    public static Comparator<Neo4jInstance> nameComparator() 
    {
        return new Comparator<Neo4jInstance>() 
        {
            @Override
            public int compare(Neo4jInstance instance1, Neo4jInstance instance2) 
            {
                String name1 = instance1.getInstanceName();
                String name2 = instance2.getInstanceName();
                return name1.compareTo(name2);
            }
        };
    }     
}
