package jp.colopl.libs.felica;

public interface FelicaCallback {

	public void successOpenFelica(final Felica felicaLib, final MobileFelicaClient mfc);
	public void failedOpenFelica(final Felica felicaLib, final int errorTypeConnectFailed, Exception e);
}
