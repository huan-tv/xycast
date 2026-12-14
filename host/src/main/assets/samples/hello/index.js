/*
 * Placeholder entry for the sample bundle.
 *
 * This file exists so BundleLoader has something to validate: the loader checks that manifest.json
 * parses and that the entry it names is really present. It is not executed by v0.1.0, because no
 * engine is mounted yet — when an engine adapter is added, this is the first script it will run.
 */
(function (host) {
  'use strict';

  host.onReady(function () {
    host.log('hello bundle mounted, SPI ' + host.spiVersion());
  });
})(typeof xycast !== 'undefined' ? xycast : {onReady: function () {}, log: function () {}, spiVersion: function () { return 1; }});
