package com.infoworks.ledgerbook.accounting.head;


import com.infoworks.generalledger.entities.Client;
import com.infoworks.generalledger.exception.InfrastructureException;
import com.infoworks.generalledger.services.AccountService;
import com.infoworks.generalledger.services.TransferService;
import com.infoworks.ledgerbook.accounting.dependency.ContextResolver;
import com.infoworks.ledgerbook.connector.SourceConnector;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 */
public abstract class AbstractAccountingConcept implements AutoCloseable{

    protected Logger LOG = Logger.getLogger(this.getClass().getSimpleName());
    private TransferService transferService;
    private AccountService accountService;
    private ContextResolver factory;

    protected void init(String className, SourceConnector connector, Client ref) throws InfrastructureException {
        try {
            factory = (ContextResolver) Class.forName(className).newInstance();
            transferService = factory.getTransferService();
            accountService = factory.getAccountService();
            factory.configureDataSource(connector);
            factory.configureRepositories(connector, ref);
        } catch (Exception e) {
            LOG.log(Level.WARNING, e.getMessage(), e);
            throw new InfrastructureException(e.getCause());
        }
    }

    public TransferService getTransferService() {
        return transferService;
    }

    public AccountService getAccountService() {
        return accountService;
    }

    @Override
    public void close() {
        try {
            if (factory != null) factory.close();
        } catch (Exception e) {
            LOG.log(Level.WARNING, e.getMessage(), e);
        }
    }
}
