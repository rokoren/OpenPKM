/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.awt.Image;
import javax.swing.Icon;

/**
 *
 * @author Rok Koren
 */
public interface IconsProvider 
{
    Image getImage(ICON icon);
    Icon getIcon(ICON icon);
    
    public enum ICON 
    {
        WEB_PAGE,
        RAINDROP,
        INSTAPAPER,
        TRELLO,
        NOTEBOOKS,
        PROJECTS,
        HOME_PAGE,
        BLOG,
        NOTES,
        ARTICLES,
        BOOKS,
        BOOK,
        DOCUMENTS,
        REPORTS,
        REPORT,
        HEART,
        BUSINESS,
        BANK,
        USER,
        TOOLS,
        BALANCE,                      
        LINKS,
        PICTURES,
        YOUTUBE_VIDEO,
        YOUTUBE_CHANNEL,
        RSS_CHANNEL,        
        GITHUB,
        GITLAB, 
        FACEBOOK,
        TWITTER,
        LINKEDIN,
        CHANNEL,
        TASK,
        DONE,
        WATCH_LATER,
        READ_LATER,
        CHECK,
        UNCHECK,
        ATTACHMENT,
        BULLET_RED,
        BULLET_GREEN,
        BULLET_BLUE,        
        BULLET_BELL,
        BULLET_STAR, 
        BULLET_DELETE,
        BULLET_MAGNIFY,
        TAG_YELLOW,
        TAG_HASH,
        TAG_PURPLE,
        TAG_BLUE,
        TAG_RED,
        TAG_GREEN,
        TAG_ORANGE,
        TAG_PINK, 
        FILE_PDF,
        FILE_PNG,
        FILE_JPG,
        FILE_GIF,
        FILE_MP4, 
        BIN,
        COMMENTS,
        STATEMENT,
        QUESTION,
        VIDEOS;    
    }     
}
