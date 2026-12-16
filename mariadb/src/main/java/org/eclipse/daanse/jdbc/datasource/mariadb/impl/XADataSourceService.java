/*
* Copyright (c) 2025 Contributors to the Eclipse Foundation.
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
package org.eclipse.daanse.jdbc.datasource.mariadb.impl;

import java.sql.SQLException;
import java.util.Map;

import javax.sql.XADataSource;

import org.eclipse.daanse.jdbc.datasource.common.AbstractXADataSource;
import org.eclipse.daanse.jdbc.datasource.common.DataSourceCommonUtils;
import org.eclipse.daanse.jdbc.datasource.common.annotation.prototype.DataSourceMetaData;
import org.eclipse.daanse.jdbc.datasource.mariadb.api.Constants;
import org.eclipse.daanse.jdbc.datasource.mariadb.api.ocd.XaDsConfig;
import org.mariadb.jdbc.MariaDbDataSource;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.ServiceScope;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Designate(ocd = XaDsConfig.class, factory = true)
@Component(service = XADataSource.class, scope = ServiceScope.SINGLETON, configurationPid = Constants.PID_XA_DATASOURCE)
@DataSourceMetaData(subprotocol = Constants.SUBPROTOCOL)
public class XADataSourceService extends AbstractXADataSource {
    private static final Logger LOGGER = LoggerFactory.getLogger(XADataSourceService.class);

    private MariaDbDataSource ds;

    @Activate
    public XADataSourceService(Map<String, Object> configMap) throws SQLException {
        super();
        this.ds = new MariaDbDataSource();

        try {
            Util.doConfig(ds, configMap);
        } catch (SQLException e) {
            Map<String, Object> safeConfigMap = DataSourceCommonUtils.createSafeConfigMapForLogging(configMap);
            LOGGER.error("Failed to configure MariaDb DataSource with config: {}", safeConfigMap, e);
            throw e;
        }
    }

    // no @Modified to force consumed Services get new configured connections.

    @Deactivate
    public void deactivate() {
        LOGGER.debug("deactivated");
    }

    @Override
    protected XADataSource ds() {
        return ds;
    }

}
