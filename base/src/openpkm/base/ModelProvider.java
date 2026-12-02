/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import javax.swing.DefaultComboBoxModel;

/**
 *
 * @author Rok Koren
 */
public interface ModelProvider 
{
    DefaultComboBoxModel<FileTypeProvider> getFileTypes();
    DefaultComboBoxModel<VisibilityProvider.Modifier> getVisibiltyModifiers();
}
