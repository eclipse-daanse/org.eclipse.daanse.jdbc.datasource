/*
* Copyright (c) 2024 Contributors to the Eclipse Foundation.
*
* This program and the accompanying materials are made
* available under the terms of the Eclipse Public License 2.0
* which is available at https://www.eclipse.org/legal/epl-2.0/
*
* SPDX-License-Identifier: EPL-2.0
*
* Contributors:
*   SmartCity Jena - initial
*   Stefan Bischof (bipolis.org) - initial
*/
package org.eclipse.daanse.jdbc.datasource.oracle.impl;

import java.sql.SQLException;
import java.util.Map;
import java.util.function.Consumer;

import org.eclipse.daanse.jdbc.datasource.oracle.api.Constants;

import oracle.jdbc.datasource.impl.OracleDataSource;

public class Util {

    private Util() {
        // constructor
    }

    public static void doConfig(OracleDataSource ds, Map<String, Object> configMap) {
        ds.setDriverType("thin");
        setValueFromMap(ds::setUser, configMap, Constants.DATASOURCE_PROPERTY_USER);
        setValueFromMap(ds::setPassword, configMap, Constants.DATASOURCE_PROPERTY_PASSWORD);

        setValueFromMap(ds::setServiceName, configMap, Constants.DATASOURCE_PROPERTY_SERVICENAME);

        if (configMap.containsKey(Constants.DATASOURCE_PROPERTY_PORTNUMBER)) {
            Object portObj = configMap.get(Constants.DATASOURCE_PROPERTY_PORTNUMBER);
            if (portObj instanceof Integer) {
                ds.setPortNumber((Integer) portObj);
            } else if (portObj instanceof String) {
                try {
                    int port = Integer.parseInt((String) portObj);
                    ds.setPortNumber(port);
                } catch (NumberFormatException e) {
                    // ignore, do not set port
                }
            }
        }

        setValueFromMap(ds::setServerName, configMap, Constants.DATASOURCE_PROPERTY_SERVERNAME);
        setValueFromMap(ds::setDatabaseName, configMap, Constants.DATASOURCE_PROPERTY_DATABASENAME);

        // oracle.jdbc.defaultRowPrefetch: rows per fetch round trip (driver
        // default 10). Only set when configured > 0 so the driver default is
        // untouched otherwise.
        int defaultRowPrefetch = intValue(configMap.get(Constants.DATASOURCE_PROPERTY_DEFAULTROWPREFETCH));
        if (defaultRowPrefetch > 0) {
            try {
                ds.setConnectionProperty("oracle.jdbc.defaultRowPrefetch", Integer.toString(defaultRowPrefetch));
            } catch (SQLException e) {
                throw new IllegalStateException("could not set oracle.jdbc.defaultRowPrefetch", e);
            }
        }
    }

    private static int intValue(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String string) {
            try {
                return Integer.parseInt(string.trim());
            } catch (NumberFormatException e) {
                // ignore, do not set the property
            }
        }
        return 0;
    }

    @SuppressWarnings("unchecked")
    private static <T> void setValueFromMap(Consumer<T> setterMethod, Map<String, Object> configMap, String propName) {
        if (configMap.containsKey(propName)) {
            T value = (T) configMap.get(propName);
            if (value != null) {
                setterMethod.accept(value);
            }
        }
    }
}
