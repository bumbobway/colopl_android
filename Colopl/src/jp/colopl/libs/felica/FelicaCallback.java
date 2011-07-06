package jp.colopl.libs.felica;

public interface FelicaCallback {

	public void successOpenFelica(final FelicaLib felicaLib, final MobileFelicaClient mfc);
	public void failedOpenFelica(final FelicaLib felicaLib, final int errorTypeConnectFailed, Exception e);
}
