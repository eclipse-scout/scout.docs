/*
 * Copyright (c) 2010, 2026 BSI Business Systems Integration AG
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 */
package org.eclipse.scout.contacts.client;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

import org.eclipse.scout.contacts.client.OptionsForm.MainBox.GroupBox.DenseRadioButtonGroup;
import org.eclipse.scout.contacts.client.OptionsForm.MainBox.GroupBox.DeviceTypeField;
import org.eclipse.scout.contacts.client.OptionsForm.MainBox.GroupBox.LocaleField;
import org.eclipse.scout.contacts.client.OptionsForm.MainBox.GroupBox.UiThemeField;
import org.eclipse.scout.contacts.client.common.AvailableLocaleLookupCall;
import org.eclipse.scout.contacts.shared.UiThemeCodeType;
import org.eclipse.scout.contacts.shared.UiThemeCodeType.DefaultCode;
import org.eclipse.scout.rt.client.AbstractClientSession;
import org.eclipse.scout.rt.client.session.ClientSessionProvider;
import org.eclipse.scout.rt.client.ui.ClientUIPreferences;
import org.eclipse.scout.rt.client.ui.form.AbstractForm;
import org.eclipse.scout.rt.client.ui.form.fields.button.AbstractOkButton;
import org.eclipse.scout.rt.client.ui.form.fields.button.AbstractRadioButton;
import org.eclipse.scout.rt.client.ui.form.fields.groupbox.AbstractGroupBox;
import org.eclipse.scout.rt.client.ui.form.fields.radiobuttongroup.AbstractRadioButtonGroup;
import org.eclipse.scout.rt.client.ui.form.fields.smartfield.AbstractSmartField;
import org.eclipse.scout.rt.platform.Order;
import org.eclipse.scout.rt.platform.classid.ClassId;
import org.eclipse.scout.rt.platform.text.TEXTS;
import org.eclipse.scout.rt.platform.util.ObjectUtility;
import org.eclipse.scout.rt.shared.services.common.code.ICodeType;
import org.eclipse.scout.rt.shared.services.lookup.ILookupCall;
import org.eclipse.scout.rt.shared.services.lookup.ILookupRow;
import org.eclipse.scout.rt.shared.services.lookup.LocalLookupCall;
import org.eclipse.scout.rt.shared.services.lookup.LookupRow;
import org.eclipse.scout.rt.shared.ui.IUiDeviceType;
import org.eclipse.scout.rt.shared.ui.UiDeviceType;

@ClassId("002c674c-1e3e-42ca-9fcb-6831fb50fdb6")
public class OptionsForm extends AbstractForm {

  @Override
  protected String getConfiguredTitle() {
    return TEXTS.get("Options");
  }

  @Override
  protected void execInitForm() {
    String theme = ObjectUtility.nvl(getDesktop().getTheme(), DefaultCode.ID);
    getUiThemeField().setValue(theme);
    getDenseRadioButtonGroup().setValue(getDesktop().isDense());

    String localeString = ClientUIPreferences.getClientPreferences(ClientSession.get()).get(ClientSession.PREF_USER_LOCALE, null);
    if (localeString != null) {
      getLocaleField().setValue(Locale.forLanguageTag(localeString));
    }
    getDeviceTypeField().setValue(ObjectUtility.nvl(getDesktop().getDeviceType(), P_DeviceTypeLookupCall.DEVICE_TYPE_AUTOMATIC));
  }

  public MainBox getMainBox() {
    return getFieldByClass(MainBox.class);
  }

  public UiThemeField getUiThemeField() {
    return getFieldByClass(UiThemeField.class);
  }

  public DenseRadioButtonGroup getDenseRadioButtonGroup() {
    return getFieldByClass(DenseRadioButtonGroup.class);
  }

  public DeviceTypeField getDeviceTypeField() {
    return getFieldByClass(DeviceTypeField.class);
  }

  public LocaleField getLocaleField() {
    return getFieldByClass(LocaleField.class);
  }

  protected void storeOptions() {
    // Not inside form handler, because the form is used in a FormToolButton without a handler
    getDesktop().setTheme(getUiThemeField().getValue());
    getDesktop().setDense(getDenseRadioButtonGroup().getValue());
    boolean deviceTypeChanged = getDesktop().getDeviceType() != getDeviceTypeField().getValue();
    Locale locale = ObjectUtility.nvl(getLocaleField().getValue(), Locale.getDefault());
    boolean localeChanged = ClientUIPreferences.getClientPreferences(ClientSession.get()).put(ClientSession.PREF_USER_LOCALE, locale.toLanguageTag());
    if (!localeChanged && !deviceTypeChanged) {
      return;
    }

    if (!getDesktop().continueReloadingSessionConsideringUnsavedForms(Predicate.not(OptionsForm.this::equals))) {
      setFormStored(false);
      return;
    }

    if (deviceTypeChanged) {
      // this will trigger a client session reload by itself when needed
      getDesktop().setDeviceType(getDeviceTypeField().getValue() == P_DeviceTypeLookupCall.DEVICE_TYPE_AUTOMATIC ? null : getDeviceTypeField().getValue());
    }
    if (localeChanged) {
      ClientUIPreferences.getClientPreferences(ClientSession.get()).flush();
      if (!deviceTypeChanged) {
        ClientSessionProvider.currentSession().stop(AbstractClientSession.EXIT_CODE_RELOAD_SESSION);
      }
    }
  }

  @Order(10)
  @ClassId("ee807573-30b8-45e1-bdb3-1c487593a8db")
  public class MainBox extends AbstractGroupBox {

    @Override
    protected int getConfiguredGridW() {
      return 1;
    }

    @Order(10)
    @ClassId("cc3211b3-6be4-4a2b-ba56-f1fe616148b5")
    public class GroupBox extends AbstractGroupBox {

      @Override
      protected int getConfiguredGridW() {
        return 1;
      }

      @Override
      protected int getConfiguredGridColumnCount() {
        return 1;
      }

      @Order(10)
      @ClassId("37402c2b-8d3c-4fed-92bd-fdc5cc0869a1")
      public class UiThemeField extends AbstractSmartField<String> {

        @Override
        protected String getConfiguredLabel() {
          return TEXTS.get("UiTheme");
        }

        @Override
        protected boolean getConfiguredStatusVisible() {
          return false;
        }

        @Override
        protected Class<? extends ICodeType<?, String>> getConfiguredCodeType() {
          return UiThemeCodeType.class;
        }

        @Override
        protected boolean getConfiguredMandatory() {
          return true;
        }
      }

      @Order(20)
      @ClassId("15fbb4f3-c97b-41a0-8baf-1fafa4aad4ef")
      public class DenseRadioButtonGroup extends AbstractRadioButtonGroup<Boolean> {

        @Override
        protected String getConfiguredLabel() {
          return TEXTS.get("Layout");
        }

        @Order(10)
        @ClassId("72dff217-a9b0-4678-8730-d085f02f3667")
        public class DefaultButton extends AbstractRadioButton<Boolean> {

          @Override
          protected String getConfiguredLabel() {
            return TEXTS.get("Default");
          }

          @Override
          protected Boolean getConfiguredRadioValue() {
            return Boolean.FALSE;
          }
        }

        @Order(20)
        @ClassId("2d15c429-6154-4017-b470-21e94e107667")
        public class DenseButton extends AbstractRadioButton<Boolean> {

          @Override
          protected String getConfiguredLabel() {
            return TEXTS.get("Dense");
          }

          @Override
          protected Boolean getConfiguredRadioValue() {
            return Boolean.TRUE;
          }
        }
      }

      @Order(30)
      @ClassId("7fb9dab3-9474-4579-a0d1-139c4028fd6a")
      public class LocaleField extends AbstractSmartField<Locale> {

        @Override
        protected String getConfiguredLabel() {
          return TEXTS.get("Language");
        }

        @Override
        protected boolean getConfiguredStatusVisible() {
          return false;
        }

        @Override
        protected Class<? extends ILookupCall<Locale>> getConfiguredLookupCall() {
          return (Class<? extends ILookupCall<Locale>>) AvailableLocaleLookupCall.class;
        }
      }

      @Order(40)
      @ClassId("88cdb6fe-8658-44ea-9247-8371ae2cd82c")
      public class DeviceTypeField extends AbstractSmartField<IUiDeviceType> {
        @Override
        protected String getConfiguredLabel() {
          return TEXTS.get("DeviceType");
        }

        @Override
        protected boolean getConfiguredStatusVisible() {
          return false;
        }

        @Override
        protected boolean getConfiguredMandatory() {
          return true;
        }

        @Override
        protected Class<? extends ILookupCall<IUiDeviceType>> getConfiguredLookupCall() {
          return P_DeviceTypeLookupCall.class;
        }
      }
    }

    @Order(10)
    @ClassId("d19e24a6-2b9a-48ec-8cc1-081bf01f8765")
    public class ApplyButton extends AbstractOkButton {

      @Override
      protected String getConfiguredLabel() {
        return TEXTS.get("Apply");
      }

      @Override
      protected void execClickAction() {
        storeOptions();
      }
    }
  }

  @ClassId("d03c6e96-c65e-49a2-8d92-2011b7350d3e")
  public static class P_DeviceTypeLookupCall extends LocalLookupCall<IUiDeviceType> {

    @Serial
    private static final long serialVersionUID = 1L;
    private static final IUiDeviceType DEVICE_TYPE_AUTOMATIC = () -> null;

    @Override
    protected List<? extends ILookupRow<IUiDeviceType>> execCreateLookupRows() {
      var rows = new ArrayList<ILookupRow<IUiDeviceType>>();
      rows.add(new LookupRow<>(DEVICE_TYPE_AUTOMATIC, TEXTS.get("AutomaticRecognition")));
      rows.add(new LookupRow<>(UiDeviceType.DESKTOP, TEXTS.get("Desktop")));
      rows.add(new LookupRow<>(UiDeviceType.TABLET, TEXTS.get("Tablet")));
      rows.add(new LookupRow<>(UiDeviceType.MOBILE, TEXTS.get("Mobile")));
      return rows;
    }
  }
}
