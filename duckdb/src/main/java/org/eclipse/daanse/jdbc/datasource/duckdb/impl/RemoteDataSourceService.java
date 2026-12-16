/*
* Copyright (c) 2026 Contributors to the Eclipse Foundation.
*
* This program and the accompanying materials are made
* available under the terms of the Eclipse Public License 2.0
* which is available at https://www.eclipse.org/legal/epl-2.0/
*
* SPDX-License-Identifier: EPL-2.0
*
* Contributors:
*   SmartCity Jena - initial
*/
package org.eclipse.daanse.jdbc.datasource.duckdb.impl;

import java.sql.SQLException;
import java.util.Map;

import javax.sql.DataSource;

import org.eclipse.daanse.jdbc.datasource.common.AbstractDataSource;
import org.eclipse.daanse.jdbc.datasource.common.DataSourceCommonUtils;
import org.eclipse.daanse.jdbc.datasource.common.annotation.prototype.DataSourceMetaData;
import org.eclipse.daanse.jdbc.datasource.duckdb.api.Constants;
import org.eclipse.daanse.jdbc.datasource.duckdb.api.ocd.RemoteDsConfig;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.ServiceScope;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client of a remote DuckDB server (Quack protocol). Same SQL dialect as the
 * embedded database, hence the same subprotocol.
 */
@Designate(ocd = RemoteDsConfig.class, factory = true)
@Component(service = DataSource.class, scope = ServiceScope.SINGLETON, configurationPid = Constants.PID_REMOTE_DATASOURCE)
@DataSourceMetaData(subprotocol = Constants.SUBPROTOCOL)
public class RemoteDataSourceService extends AbstractDataSource {
    private static final Logger LOGGER = LoggerFactory.getLogger(RemoteDataSourceService.class);

    private DuckDbDataSource ds;

    @Activate
    public RemoteDataSourceService(Map<String, Object> configMap) throws SQLException {
        super();
        try {
            this.ds = Util.createRemoteDataSource(configMap);
        } catch (Exception e) {
            Map<String, Object> safeConfigMap = DataSourceCommonUtils.createSafeConfigMapForLogging(configMap);
            LOGGER.error("Failed to configure remote DuckDB DataSource with config: {}", safeConfigMap, e);
            throw new SQLException(e);
        }
    }

    // no @Modified to force consumed Services get new configured connections.

    @Deactivate
    public void deactivate() {
        // Closes the local database the remote is attached to, and with it the connection to the remote.
        try {
            ds.close();
        } catch (SQLException e) {
            LOGGER.warn("closing the remote duckdb DataSource failed", e);
        }
        LOGGER.debug("deactivated");
    }

    @Override
    protected DataSource ds() {
        return ds;
    }

}
