CREATE DATABASE bravofit;

CREATE USER bravofit_api_user WITH ENCRYPTED PASSWORD 'bravofit_api';
GRANT ALL PRIVILEGES ON DATABASE bravofit TO bravofit_api_user;

CREATE DATABASE bravofit_test;
CREATE USER test_user WITH ENCRYPTED PASSWORD 'testpw';
GRANT ALL PRIVILEGES ON DATABASE bravofit_test TO test_user;